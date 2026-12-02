package com.igg.api.service.push;

import cn.hutool.core.util.StrUtil;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.utils.ToolUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RMap;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 推送日统计（与 igg-push 共用 {@link RedisConstant#PUSH_STAT_KEY}）。
 * key: push_stat_{packageId}_{pushType}_{dayth}；field: userCount / pushCount / delayUserCount
 */
@Slf4j
@Service
public class PushStatService {

    public static final String FIELD_USER_COUNT = "userCount";
    public static final String FIELD_PUSH_COUNT = "pushCount";

    @Resource(name = "redisQueue")
    private RedissonClient redissonClient;

    public void increaseUserCount(String packageId, int pushType, int count) {
        incr(packageId, pushType, FIELD_USER_COUNT, count);
    }

    /**
     * 读取指定日统计 map（无数据返回空 map）
     */
    public Map<String, Integer> getDailyStat(String packageId, int pushType, int dayth) {
        if (StrUtil.isBlank(packageId)) {
            return Collections.emptyMap();
        }
        try {
            String key = String.format(RedisConstant.PUSH_STAT_KEY, packageId, pushType, dayth);
            RMap<String, Integer> map = redissonClient.getMap(key);
            if (map == null || map.isEmpty()) {
                return Collections.emptyMap();
            }
            return new HashMap<>(map.readAllMap());
        } catch (Exception e) {
            log.error("getDailyStat error packageId={} pushType={} dayth={}", packageId, pushType, dayth, e);
            return Collections.emptyMap();
        }
    }

    public int getField(Map<String, Integer> stat, String field) {
        if (stat == null || field == null) {
            return 0;
        }
        Integer v = stat.get(field);
        return v == null ? 0 : v;
    }

    /** 当前业务日序号（与 incr 写 key 一致） */
    public static int currentDayth() {
        return (ToolUtils.getCurrentTime() + 86399) / 86400;
    }

    /** 上一完整业务日（供每日汇总） */
    public static int yesterdayDayth() {
        return currentDayth() - 1;
    }

    private void incr(String packageId, int pushType, String field, int count) {
        if (count <= 0 || packageId == null || packageId.isBlank()) {
            return;
        }
        try {
            String key = String.format(RedisConstant.PUSH_STAT_KEY, packageId, pushType, currentDayth());
            RMap<String, Integer> map = redissonClient.getMap(key);
            map.compute(field, (k, v) -> Objects.isNull(v) ? count : v + count);
            map.expire(Duration.ofDays(3));
        } catch (Exception e) {
            log.error("incr push {} error", field, e);
        }
    }
}
