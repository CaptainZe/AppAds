package com.igg.api.scheduler.push;

import cn.hutool.core.collection.CollUtil;
import com.igg.api.domain.vo.push.NoticeEventVo;
import com.igg.api.service.push.NoticeConfService;
import com.igg.api.service.push.PushService;
import com.igg.api.utils.PushUtils;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.utils.EnvUtils;
import com.igg.common.core.utils.JsonUtils;
import com.igg.common.core.utils.ToolUtils;
import com.igg.mybatis.domain.push.NoticeConf;
import com.igg.redis.utils.RedisUtils;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 业务推送调度：扫 conf 入事件队列；有界线程池消费事件 → doPush。
 * <p>禁止裸 {@code new Thread()} 常驻循环。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NoticeScheduler {

    private static final int TRIGGER_WINDOW_SEC = 600;
    private static final int EVENT_DELAY_DROP_SEC = 3600;

    private final NoticeConfService noticeConfService;
    private final PushService pushService;

    private final AtomicBoolean closed = new AtomicBoolean(false);
    private final AtomicLong lastActiveMs = new AtomicLong(System.currentTimeMillis());

    private ThreadPoolTaskExecutor eventExecutor;

    @Value("${task.push.notice-consume-threads:2}")
    private int consumeThreads;

    @PostConstruct
    public void init() {
        // 对齐 AVM：仅 prod 启事件消费，避免非生产环境误消费共享队列
        if (!EnvUtils.isProd()) {
            log.info("[notice-scheduler] skip start, not prod");
            return;
        }
        int n = Math.max(1, Math.min(consumeThreads, 16));
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setThreadNamePrefix("notice-event-");
        executor.setCorePoolSize(n);
        executor.setMaxPoolSize(n);
        executor.setQueueCapacity(0);
        executor.setKeepAliveSeconds(0);
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        this.eventExecutor = executor;
        for (int i = 0; i < n; i++) {
            executor.execute(this::consumeLoop);
        }
        log.info("[notice-scheduler] started consumeThreads={}", n);
    }

    @PreDestroy
    public void destroy() {
        closed.set(true);
        if (eventExecutor != null) {
            eventExecutor.shutdown();
        }
        log.info("[notice-scheduler] closed");
    }

    /**
     * 每 10 分钟按 trigger_time 窗口捞启用任务入事件队列
     */
    @Scheduled(cron = "${task.cron.push-notice-check:0 0,10,20,30,40,50 * * * ?}")
    public void checkNotice() {
        if (!EnvUtils.isProd()) {
            return;
        }
        if (closed.get()) {
            return;
        }
        if (!RedisUtils.setObjectIfAbsent(RedisConstant.PUSH_NOTICE_CHECK_LOCK, "1", Duration.ofSeconds(60))) {
            log.info("[notice-scheduler] check lock held, skip");
            return;
        }
        try {
            long begin = System.currentTimeMillis();
            int curSecond = ToolUtils.getCurrentTime() % 3600;
            List<NoticeConf> noticeConfList = new ArrayList<>();
            if (curSecond >= TRIGGER_WINDOW_SEC) {
                noticeConfList.addAll(noticeConfService.queryByTriggerWindow(
                    curSecond - TRIGGER_WINDOW_SEC, curSecond));
            } else {
                noticeConfList.addAll(noticeConfService.queryByTriggerWindow(
                    3600 + curSecond - TRIGGER_WINDOW_SEC, 3600));
                noticeConfList.addAll(noticeConfService.queryByTriggerWindow(0, curSecond));
            }
            if (CollUtil.isEmpty(noticeConfList)) {
                log.info("[notice-scheduler] check empty curSecond={}", curSecond);
                return;
            }
            for (NoticeConf conf : noticeConfList) {
                NoticeEventVo event = new NoticeEventVo();
                event.setNoticeConf(conf);
                event.setCreateTime(ToolUtils.getCurrentTime());
                pushService.pushNoticeEventToQueue(event);
                log.info("[notice-scheduler] enqueued conf={}", JsonUtils.toJsonString(conf));
            }
            log.info("[notice-scheduler] check done curSecond={} size={} costMs={}",
                curSecond, noticeConfList.size(), System.currentTimeMillis() - begin);
        } catch (Exception e) {
            log.error("[notice-scheduler] check error", e);
        } finally {
            RedisUtils.deleteObject(RedisConstant.PUSH_NOTICE_CHECK_LOCK);
        }
    }

    /** 探活：记录队列长度与消费线程活跃时间 */
    @Scheduled(cron = "${task.cron.push-notice-pop-watch:10/30 * * * * ?}")
    public void watchConsumer() {
        if (!EnvUtils.isProd() || closed.get()) {
            return;
        }
        long idleMs = System.currentTimeMillis() - lastActiveMs.get();
        long qLen = pushService.getNoticeEventQueueLen();
        log.info("[notice-scheduler] watch idleMs={} queueLen={}", idleMs, qLen);
        if (idleMs >= 300_000L) {
            log.warn("[notice-scheduler] consumer idle too long idleMs={} queueLen={}", idleMs, qLen);
        }
    }

    private void consumeLoop() {
        String name = Thread.currentThread().getName();
        log.info("[notice-scheduler] consumer start {}", name);
        while (!closed.get()) {
            lastActiveMs.set(System.currentTimeMillis());
            try {
                NoticeEventVo event = pushService.popNoticeEventFromQueue();
                if (event == null) {
                    PushUtils.threadSleep(10_000L);
                    continue;
                }
                if (event.getNoticeConf() == null) {
                    log.error("[notice-scheduler] event conf null, skip");
                    continue;
                }
                if (event.getCreateTime() != null) {
                    int delaySec = ToolUtils.getCurrentTime() - event.getCreateTime();
                    if (delaySec > EVENT_DELAY_DROP_SEC) {
                        log.error("[notice-scheduler] event too delayed drop delaySec={} queueLen={}",
                            delaySec, pushService.getNoticeEventQueueLen());
                        continue;
                    }
                }
                pushService.doPush(event);
            } catch (Exception e) {
                log.error("[notice-scheduler] consumer error {}", name, e);
                PushUtils.threadSleep(3000L);
            }
        }
        log.info("[notice-scheduler] consumer end {}", name);
    }
}
