package com.igg.api.scheduler.push;

import cn.hutool.core.collection.CollUtil;
import com.igg.api.service.push.NoticeUserConfService;
import com.igg.api.service.push.PushUserService;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.utils.EnvUtils;
import com.igg.mybatis.domain.push.NoticeUserConf;
import com.igg.redis.utils.RedisUtils;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * 按启用的 notice_user_conf 刷待推用户 Redis 队列（无 scene）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PushUserCacheScheduler {

    private final NoticeUserConfService noticeUserConfService;
    private final PushUserService pushUserService;

    private final AtomicBoolean closed = new AtomicBoolean(false);

    @Value("${task.push.user-cache-threads:2}")
    private int asyncThreadCount;

    @PreDestroy
    public void destroy() {
        closed.set(true);
        log.info("[push-user-cache] closed");
    }

    /** 建议每小时；可用配置覆盖 */
    @Scheduled(cron = "${task.cron.push-user-cache:59 30 */1 * * ?}")
    public void refreshUserCache() {
        // 对齐 AVM：仅 prod 定时刷用户队列；QA 可走推送工具手动刷新
        if (!EnvUtils.isProd()) {
            return;
        }
        if (closed.get()) {
            return;
        }
        // ES 全量刷包可能远超 1 分钟；锁须覆盖整次刷新，避免多实例并行重建
        if (!RedisUtils.setObjectIfAbsent(RedisConstant.PUSH_USER_QUEUE_CACHE_LOCK, "1", Duration.ofMinutes(30))) {
            log.info("[push-user-cache] lock held, skip");
            return;
        }
        try {
            long begin = System.currentTimeMillis();
            List<NoticeUserConf> confList = noticeUserConfService.listEnabled();
            if (CollUtil.isEmpty(confList)) {
                log.warn("[push-user-cache] no enabled userConf");
                return;
            }
            List<String> packageIds = confList.stream()
                .map(NoticeUserConf::getPackageId)
                .collect(Collectors.toList());

            int threads = Math.max(1, Math.min(asyncThreadCount, 8));
            if (threads <= 1 || confList.size() == 1) {
                for (NoticeUserConf conf : confList) {
                    if (closed.get()) {
                        break;
                    }
                    pushUserService.buildUserQueueCache(conf);
                }
            } else {
                ExecutorService pool = Executors.newFixedThreadPool(threads);
                try {
                    List<CompletableFuture<Void>> futures = confList.stream()
                        .map(conf -> CompletableFuture.runAsync(() -> {
                            if (!closed.get()) {
                                pushUserService.buildUserQueueCache(conf);
                            }
                        }, pool))
                        .toList();
                    CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();
                } finally {
                    pool.shutdown();
                    try {
                        if (!pool.awaitTermination(5, TimeUnit.MINUTES)) {
                            pool.shutdownNow();
                        }
                    } catch (InterruptedException e) {
                        pool.shutdownNow();
                        Thread.currentThread().interrupt();
                    }
                }
            }
            log.info("[push-user-cache] done packages={} costMs={}", packageIds, System.currentTimeMillis() - begin);
        } catch (Exception e) {
            log.error("[push-user-cache] error", e);
        } finally {
            RedisUtils.deleteObject(RedisConstant.PUSH_USER_QUEUE_CACHE_LOCK);
        }
    }
}
