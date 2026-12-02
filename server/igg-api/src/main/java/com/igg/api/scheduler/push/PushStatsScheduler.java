package com.igg.api.scheduler.push;

import com.igg.api.service.push.PushService;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.utils.EnvUtils;
import com.igg.redis.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * 推送业务日统计调度：汇总昨日 Redis 日统计（按包 × PushDataType）并 IC。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PushStatsScheduler {

    private final PushService pushService;

    @Scheduled(cron = "${task.cron.push-stats:0 59 4 * * ?}")
    public void pushStatsMonitor() {
        if (!EnvUtils.isProd()) {
            return;
        }
        if (!RedisUtils.setObjectIfAbsent(RedisConstant.PUSH_STATS_MONITOR_LOCK, "1", Duration.ofSeconds(300))) {
            log.info("[push-stats] lock held, skip");
            return;
        }
        log.info("[push-stats] monitor start");
        try {
            pushService.bizPushMonitor();
        } catch (Exception e) {
            log.error("[push-stats] error", e);
        } finally {
            RedisUtils.deleteObject(RedisConstant.PUSH_STATS_MONITOR_LOCK);
            log.info("[push-stats] monitor end");
        }
    }
}
