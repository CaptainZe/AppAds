package com.igg.push.service;

import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.domain.push.PushMessage;
import com.igg.common.core.utils.DateUtils;
import com.igg.common.core.utils.EnvUtils;
import com.igg.common.core.utils.ToolUtils;
import com.igg.redis.utils.ICMessageUtils;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RAtomicLong;
import org.redisson.api.RBucket;
import org.redisson.api.RMap;
import org.redisson.api.RedissonClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.Objects;

/**
 * 推送统计：按包日 map + FCM/APNS 小时计数（对齐 AVM StatService，保留 CF 日维度）。
 * 日统计 field: userCount（api）/ pushCount / delayUserCount；不含 invalidToken。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PushStatService {

    /** data.type 缺失时的兜底（历史联调消息）；有 type 时必须用消息内业务类型 */
    private static final int BIZ_TYPE_FALLBACK = 1;

    private final ICMessageUtils icMessageUtils;

    @Resource(name = "redisQueue")
    private RedissonClient redissonClient;

    // ----------- 按包日统计 -----------

    public void increaseDelayUserCount(String packageId, int pushType, int count) {
        incrDaily(packageId, pushType, "delayUserCount", count);
    }

    public void increaseUserCount(String packageId, int pushType, int count) {
        incrDaily(packageId, pushType, "userCount", count);
    }

    public void increasePushCount(String packageId, int pushType, int count) {
        incrDaily(packageId, pushType, "pushCount", count);
    }

    /**
     * 从 PushMessage.data.type 解析业务 PushDataType code；缺失则兜底。
     */
    public static int resolveBizPushType(PushMessage message) {
        if (message == null) {
            return BIZ_TYPE_FALLBACK;
        }
        return resolveBizPushType(message.getData());
    }

    public static int resolveBizPushType(Map<String, String> data) {
        if (data == null || data.isEmpty()) {
            return BIZ_TYPE_FALLBACK;
        }
        String type = data.get("type");
        if (type == null || type.isBlank()) {
            return BIZ_TYPE_FALLBACK;
        }
        try {
            return Integer.parseInt(type.trim());
        } catch (NumberFormatException e) {
            return BIZ_TYPE_FALLBACK;
        }
    }

    private void incrDaily(String packageId, int pushType, String field, int count) {
        if (count <= 0 || packageId == null || packageId.isBlank()) {
            return;
        }
        try {
            String key = String.format(RedisConstant.PUSH_STAT_KEY, packageId, pushType, dayth());
            RMap<String, Integer> map = redissonClient.getMap(key);
            map.compute(field, (k, v) -> Objects.isNull(v) ? count : v + count);
            map.expire(Duration.ofDays(3));
        } catch (Exception e) {
            log.error("incr push {} error", field, e);
        }
    }

    private static int dayth() {
        return (ToolUtils.getCurrentTime() + 86399) / 86400;
    }

    // ----------- 小时统计（多实例累加） -----------

    public void incrFcmSendCount(String timeIdx, long count) {
        incrHour(String.format(RedisConstant.PUSH_FCM_SEND_COUNT_IDX, timeIdx), count);
    }

    public void incrFcmFailedCount(String timeIdx, long count) {
        incrHour(String.format(RedisConstant.PUSH_FCM_FAILED_COUNT_IDX, timeIdx), count);
    }

    public void incrFcmErrorCount(String timeIdx, long count) {
        incrHour(String.format(RedisConstant.PUSH_FCM_ERROR_COUNT_IDX, timeIdx), count);
    }

    public void incrFcmMultiSendCount(String timeIdx, long count) {
        incrHour(String.format(RedisConstant.PUSH_FCM_MULTI_SEND_COUNT_IDX, timeIdx), count);
    }

    public void incrFcmMultiSendCost(String timeIdx, long cost) {
        incrHour(String.format(RedisConstant.PUSH_FCM_MULTI_SEND_COST_IDX, timeIdx), cost);
    }

    public void incrApnsSendCount(String timeIdx, long count) {
        incrHour(String.format(RedisConstant.PUSH_APNS_SEND_COUNT_IDX, timeIdx), count);
    }

    public void incrApnsFailedCount(String timeIdx, long count) {
        incrHour(String.format(RedisConstant.PUSH_APNS_FAILED_COUNT_IDX, timeIdx), count);
    }

    public void incrApnsErrorCount(String timeIdx, long count) {
        incrHour(String.format(RedisConstant.PUSH_APNS_ERROR_COUNT_IDX, timeIdx), count);
    }

    public void incrApnsSendCost(String timeIdx, long cost) {
        incrHour(String.format(RedisConstant.PUSH_APNS_SEND_COST_IDX, timeIdx), cost);
    }

    private void incrHour(String key, long count) {
        if (count <= 0) {
            return;
        }
        try {
            RAtomicLong atomic = redissonClient.getAtomicLong(key);
            atomic.addAndGet(count);
            atomic.expire(Duration.ofSeconds(RedisConstant.HOUR_EXPIRE));
        } catch (Exception e) {
            log.error("incrHour {} error", key, e);
        }
    }

    private long getHourCount(String key) {
        try {
            return redissonClient.getAtomicLong(key).get();
        } catch (Exception e) {
            log.error("getHourCount {} error", key, e);
            return 0L;
        }
    }

    /**
     * @return true 表示已有别的实例持锁（本实例应跳过）
     */
    private boolean monitorLocked(String lockKey) {
        try {
            RBucket<String> bucket = redissonClient.getBucket(lockKey);
            return !bucket.setIfAbsent("1", Duration.ofSeconds(300));
        } catch (Exception e) {
            log.error("monitorLocked {} error", lockKey, e);
            return true;
        }
    }

    /**
     * 整点汇总上一小时多实例计数并发 IC（仅 prod）。
     */
    @Scheduled(cron = "33 10 * * * ?")
    protected void pushMonitorMessage() {
        if (!EnvUtils.isProd()) {
            log.info("pushMonitorMessage skipped, not prod");
            return;
        }
        try {
            String timeIdx = DateUtils.getDateHourIndex(-1);
            String lockKey = String.format(RedisConstant.PUSH_COUNT_MONITOR_LOCK, timeIdx);
            if (monitorLocked(lockKey)) {
                log.info("pushMonitorMessage locked, lockKey:{}", lockKey);
                return;
            }

            long sendSize = getHourCount(String.format(RedisConstant.PUSH_FCM_SEND_COUNT_IDX, timeIdx));
            long failSize = getHourCount(String.format(RedisConstant.PUSH_FCM_FAILED_COUNT_IDX, timeIdx));
            long errSize = getHourCount(String.format(RedisConstant.PUSH_FCM_ERROR_COUNT_IDX, timeIdx));
            long mSendCount = getHourCount(String.format(RedisConstant.PUSH_FCM_MULTI_SEND_COUNT_IDX, timeIdx));
            long mSendCost = getHourCount(String.format(RedisConstant.PUSH_FCM_MULTI_SEND_COST_IDX, timeIdx));
            int mSendAvgCost = mSendCount > 0 ? (int) (mSendCost / mSendCount) : 0;

            if (sendSize + failSize + errSize == 0) {
                icMessageUtils.asyncSendDefUserAndRoom(
                        "[紧急错误告警] 最近一个小时没有触发过FCM推送，请联系研发人员排查处理！");
            }

            long apnsSendSize = getHourCount(String.format(RedisConstant.PUSH_APNS_SEND_COUNT_IDX, timeIdx));
            long apnsFailSize = getHourCount(String.format(RedisConstant.PUSH_APNS_FAILED_COUNT_IDX, timeIdx));
            long apnsErrSize = getHourCount(String.format(RedisConstant.PUSH_APNS_ERROR_COUNT_IDX, timeIdx));
            long apnsSendCost = getHourCount(String.format(RedisConstant.PUSH_APNS_SEND_COST_IDX, timeIdx));
            int apnsAvgCost = apnsSendSize > 0 ? (int) (apnsSendCost / apnsSendSize) : 0;

            String message = String.format(
                    "推送监控信息:\n"
                            + "FCM 上一小时累计推送了 %d 条，失败了 %d 条, 异常 %d 条, 大批量推送 %d次 平均耗时 %dms\n"
                            + "APNS 上一小时一共推送了 %d 条，失败了 %d 条, 异常 %d 条, 平均耗时 %dms\n"
                            + "timeIdx: %s",
                    sendSize, failSize, errSize, mSendCount, mSendAvgCost,
                    apnsSendSize, apnsFailSize, apnsErrSize, apnsAvgCost, timeIdx);
            icMessageUtils.asyncSendDefUserAndRoom(message);
            log.info("pushMonitorMessage done, timeIdx:{}", timeIdx);
        } catch (Exception e) {
            log.error("pushMonitorMessage Exception: {}", e.getMessage(), e);
        }
    }
}
