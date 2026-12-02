package com.igg.push.listener;

import cn.hutool.core.util.StrUtil;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.domain.push.PushMessage;
import com.igg.common.core.utils.JsonUtils;
import com.igg.common.core.utils.StringUtils;
import com.igg.common.core.utils.SysRunUtils;
import com.igg.push.constant.BaseConstant;
import com.igg.push.manager.ApnsMessageManager;
import com.igg.push.manager.FcmMessageManager;
import com.igg.push.service.PushStatService;
import com.igg.push.utils.AsyncActiveUtil;
import com.igg.redis.utils.ICMessageUtils;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBlockingQueue;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static com.igg.redis.utils.PushQueueUtils.PUSH_MESSAGE_LIST_KEY;

/**
 * 推送队列消费入口。
 */
@Component
@Order(2)
@Slf4j
@RequiredArgsConstructor
public class MessageRunner implements CommandLineRunner {

    private static final long POLL_TIMEOUT_SECONDS = 5L;

    private final FcmMessageManager fcmMessageManager;
    private final ApnsMessageManager apnsMessageManager;
    private final ICMessageUtils icMessageUtils;
    private final PushStatService pushStatService;

    /** Must match {@link com.igg.redis.utils.PushQueueUtils} / QueueUtils bean */
    @Resource(name = "redisQueue")
    private RedissonClient redissonClient;

    private long errorOutTime;
    private AtomicInteger pushCount;
    private AtomicLong pushCost;
    /** 连续超阈值次数，达到 3 次触发丢弃保护 */
    private final AtomicInteger queueOverloadCount = new AtomicInteger(0);

    @PostConstruct
    public void init() {
        errorOutTime = 0;
        pushCount = new AtomicInteger(0);
        pushCost = new AtomicLong(0L);
        AsyncActiveUtil.updatePushActive();
    }

    private void sendIcMessage(String message, String lockKey, int lockMin) {
        try {
            RLock rLock = redissonClient.getLock(lockKey);
            boolean locked = rLock.tryLock(0, lockMin, TimeUnit.MINUTES);
            if (locked) {
                icMessageUtils.asyncSendDefUserAndRoom(message);
            }
        } catch (Exception e) {
            log.error("sendIcMessage({}) Exception: {}", message, e.getMessage());
        }
    }

    private RBlockingQueue<String> pushQueue() {
        return redissonClient.getBlockingQueue(PUSH_MESSAGE_LIST_KEY);
    }

    /**
     * @return always true when loop should keep running (including empty poll / delay drop);
     *         false only on unexpected failure path that already alerted.
     */
    private boolean doPush(RBlockingQueue<String> blockingQueue) {
        try {
            String value = blockingQueue.poll(POLL_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            // 空闲也刷新心跳，避免 NLB 误判
            AsyncActiveUtil.updatePushActive();
            if (StringUtils.isBlank(value) || "null".equals(value)) {
                return true;
            }

            PushMessage pushMessage = JsonUtils.parseObject(value, PushMessage.class);
            if (pushMessage == null) {
                log.error("PushMessage parseObject fail, value:{}", value);
                return true;
            }

            if (pushMessage.getTimestamp() != null && !pushMessage.getTimestamp().equals(0L)) {
                long currentMillis = System.currentTimeMillis();
                long diff = currentMillis - pushMessage.getTimestamp();
                if (diff > BaseConstant.DELAY_TIME_ERROR) {
                    int count = 1;
                    if (pushMessage.getTokenList() != null && !pushMessage.getTokenList().isEmpty()) {
                        count = pushMessage.getTokenList().size();
                    }
                    pushStatService.increaseDelayUserCount(
                            pushMessage.getPackageId(),
                            PushStatService.resolveBizPushType(pushMessage), count);

                    if (currentMillis - errorOutTime > 10 * 1000L) {
                        errorOutTime = currentMillis;
                        long queueLen = blockingQueue.size();
                        log.error("PushMessage delay, delayTime: {}s, queueSize: {}", diff / 1000, queueLen);
                        String message = StrUtil.format(
                                "[紧急错误告警] 推送队列处理延迟超过 {} 秒，请联系研发人员 {} 排查处理. 当前队列长度: {}",
                                diff / 1000, BaseConstant.DEV_USER_INFO, queueLen);
                        sendIcMessage(message, RedisConstant.LOCK_KEY_IC_PUSH_DELAY_MESSAGE, 5);
                    }

                    // 超过 2 小时：硬丢弃（忽略 ignoreDelay）
                    if (diff > BaseConstant.DELAY_TIME_HARD_DROP) {
                        log.error("[队列监控] 延迟 {}s 超过 2 小时硬丢弃, requestId:{}",
                                diff / 1000, pushMessage.getRequestId());
                        return true;
                    }
                    // 超过 1 小时：默认丢弃；ignoreDelay != 0 仍发送
                    if (pushMessage.getIgnoreDelay() == 0) {
                        log.error("[队列监控] 延迟 {}s 超过 1 小时丢弃, requestId:{}",
                                diff / 1000, pushMessage.getRequestId());
                        return true;
                    }
                }
            }

            long begin = System.currentTimeMillis();
            handle(pushMessage);
            long cost = System.currentTimeMillis() - begin;
            pushCount.addAndGet(1);
            pushCost.addAndGet(cost);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("doPush interrupted: {}", e.getMessage());
            return false;
        } catch (Exception e) {
            long queueLen = 0L;
            try {
                queueLen = blockingQueue.size();
            } catch (Exception ignored) {
                // ignore
            }
            String message = StrUtil.format(
                    "[紧急错误告警] 推送程序处理异常，请联系研发人员 {} 排查处理. 当前队列长度: {}, Exception: {}",
                    BaseConstant.DEV_USER_INFO, queueLen, e.getMessage());
            sendIcMessage(message, RedisConstant.LOCK_KEY_IC_PUSH_ERROR_MESSAGE, 5);
            AsyncActiveUtil.updatePushActive();
            return true;
        }
    }

    /**
     * 定时队列长度监控：超阈值连续 3 次则批量丢弃并 IC。
     */
    @Scheduled(cron = "20 */1 * * * ?")
    public void monitorQueueLength() {
        if (!SysRunUtils.isRun()) {
            return;
        }
        try {
            RBlockingQueue<String> queue = pushQueue();
            long queueLen = queue.size();
            log.info("[队列监控] 当前队列长度: {}", queueLen);

            if (queueLen > BaseConstant.QUEUE_LEN_WARN) {
                int times = queueOverloadCount.incrementAndGet();
                log.error("[队列监控] 队列长度 {} 超过阈值 {}, 连续超限次数: {}",
                        queueLen, BaseConstant.QUEUE_LEN_WARN, times);
                if (times >= 3) {
                    int dropped = 0;
                    for (int i = 0; i < BaseConstant.QUEUE_DROP_BATCH; i++) {
                        String discarded = queue.poll();
                        if (discarded == null) {
                            break;
                        }
                        dropped++;
                    }
                    log.error("[队列监控] 触发过载保护，丢弃 {} 条, 丢弃后长度: {}", dropped, queue.size());
                    String message = StrUtil.format(
                            "[紧急错误告警] 推送异步队列长度超过限定阈值({})，已丢弃 {} 条保护，请联系研发人员 {} 排查. 当前长度约: {}",
                            BaseConstant.QUEUE_LEN_WARN, dropped, BaseConstant.DEV_USER_INFO, queue.size());
                    sendIcMessage(message, RedisConstant.LOCK_KEY_IC_PUSH_QUEUE_LEN_MESSAGE, 5);
                    queueOverloadCount.set(0);
                }
            } else {
                queueOverloadCount.set(0);
            }
        } catch (Exception e) {
            log.error("[队列监控] monitorQueueLength Exception: {}", e.getMessage(), e);
        }
    }

    @Override
    public void run(String... args) {
        AsyncActiveUtil.updatePushActive();
        RBlockingQueue<String> blockingQueue = pushQueue();
        log.info("[队列监控] 程序启动, 当前队列长度: {}", blockingQueue.size());
        Executors.newSingleThreadScheduledExecutor().scheduleWithFixedDelay(() -> {
            log.info("============== while begin =================");
            while (SysRunUtils.isRun()) {
                boolean ret = doPush(blockingQueue);
                if (ret && pushCount.get() >= BaseConstant.PUSH_COUNT_FOR_SLEEP) {
                    long avg = pushCost.get() / Math.max(1, pushCount.get());
                    if (avg > BaseConstant.PUSH_COST_WARN) {
                        String message = StrUtil.format(
                                "[紧急错误告警] 推送程序主线程处理耗时异常，请联系研发人员 {} 排查处理. 当前平均耗时: {}ms",
                                BaseConstant.DEV_USER_INFO, avg);
                        sendIcMessage(message, RedisConstant.LOCK_KEY_IC_PUSH_COST_MESSAGE, 60);
                    }
                    log.info("推送处理平均耗时: {}ms", avg);
                    pushCount.set(0);
                    pushCost.set(0L);
                }
            }
            log.info("============== while end =================");
        }, 0, 10, TimeUnit.SECONDS);
    }

    private void handle(PushMessage pushMessage) {
        if (pushMessage.getChannel() == null) {
            log.warn("PushMessage channel is null, requestId:{}", pushMessage.getRequestId());
            return;
        }
        switch (pushMessage.getChannel()) {
            case BaseConstant.MSG_CHANNEL_FCM -> fcmMessageManager.sendMessageFromMQ(pushMessage);
            case BaseConstant.MSG_CHANNEL_APNS -> apnsMessageManager.sendMessageFromMQ(pushMessage);
            default -> log.warn("unknown channel:{}, requestId:{}",
                    pushMessage.getChannel(), pushMessage.getRequestId());
        }
    }
}
