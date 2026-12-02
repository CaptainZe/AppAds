package com.igg.api.service.push;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.igg.api.domain.bo.push.UserQueryRedisReq;
import com.igg.api.service.base.PackageConfigService;
import com.igg.api.service.user.UserEsService;
import com.igg.api.utils.PushUtils;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.enums.YesOrNoEnum;
import com.igg.common.core.utils.JsonUtils;
import com.igg.es.entity.UserEsEntity;
import com.igg.mybatis.domain.push.NoticeUserConf;
import com.igg.redis.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBucket;
import org.redisson.api.RList;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 待推用户队列：按 packageId 刷 ES 用户进 Redis list（无 scene）
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class PushUserService {

    private static final int BUILD_PAGE_SIZE = 1000;

    private final PackageConfigService packageConfigService;
    private final UserEsService userEsService;
    private final NoticeUserConfService noticeUserConfService;

    public String getQueueKey(String packageId) {
        if (StrUtil.isBlank(packageId)) {
            return null;
        }
        try {
            RBucket<String> bucket = RedisUtils.getClient().getBucket(pkgPointerKey(packageId));
            return bucket.get();
        } catch (Exception e) {
            log.error("[push-user] getQueueKey error packageId={}", packageId, e);
            return null;
        }
    }

    public long getQueueLength(String packageId) {
        String queueKey = getQueueKey(packageId);
        if (StrUtil.isBlank(queueKey)) {
            return 0L;
        }
        try {
            return RedisUtils.getClient().<String>getList(queueKey).size();
        } catch (Exception e) {
            log.error("[push-user] getQueueLength error packageId={}", packageId, e);
            return 0L;
        }
    }

    /**
     * 按启用的 user_conf 刷该包用户队列；返回入队条数
     */
    public long buildUserQueueCache(String packageId) {
        NoticeUserConf conf = noticeUserConfService.getByPackageId(packageId);
        if (conf == null) {
            log.warn("[push-user] build skip: no enabled userConf packageId={}", packageId);
            return 0L;
        }
        return buildUserQueueCache(conf);
    }

    public long buildUserQueueCache(NoticeUserConf userConf) {
        long startMs = System.currentTimeMillis();
        if (userConf == null || StrUtil.isBlank(userConf.getPackageId())) {
            return 0L;
        }
        String packageId = userConf.getPackageId().trim();
        if (StrUtil.isBlank(packageConfigService.getPackageName(packageId))) {
            log.error("[push-user] build skip: packageName missing packageId={}", packageId);
            return 0L;
        }

        String pointerKey = pkgPointerKey(packageId);
        String queueKey = String.format(RedisConstant.PUSH_USER_QUEUE_KEY, packageId, System.currentTimeMillis());

        Long minLastTimeMs = null;
        Integer activeDays = userConf.getActiveDays();
        if (activeDays != null && activeDays > 0) {
            minLastTimeMs = System.currentTimeMillis() - activeDays * 86400_000L;
        }
        long minVersion = userConf.getMinVersion() == null ? 0L : userConf.getMinVersion();

        RList<String> list = RedisUtils.getClient().getList(queueKey);
        long[] total = {0L};
        userEsService.scrollForPush(packageId, minLastTimeMs, BUILD_PAGE_SIZE, page -> {
            List<String> batch = new ArrayList<>(page.size());
            for (UserEsEntity user : page) {
                if (user == null || StrUtil.isBlank(user.getFcmToken())) {
                    continue;
                }
                if (minVersion > 0 && PushUtils.parseAppVersion(user.getAppVersion()) < minVersion) {
                    continue;
                }
                PushUtils.slimUser(user);
                batch.add(JsonUtils.toJsonString(user));
            }
            if (CollUtil.isNotEmpty(batch)) {
                list.addAll(batch);
                total[0] += batch.size();
            }
        });

        list.expire(Duration.ofSeconds(RedisConstant.DAY_EXPIRE * 2L));
        if (total[0] > 0) {
            RBucket<String> pointer = RedisUtils.getClient().getBucket(pointerKey);
            pointer.set(queueKey, Duration.ofSeconds(RedisConstant.DAY_EXPIRE));
        }
        log.info("[push-user] build done packageId={} size={} queueKey={} costMs={}",
            packageId, total[0], queueKey, System.currentTimeMillis() - startMs);
        return total[0];
    }

    /**
     * 从队列游标取一批用户；测试模式直接返回指定 userId
     */
    public List<UserEsEntity> queryTargetUsers(UserQueryRedisReq param) {
        if (param == null) {
            return List.of();
        }
        if (YesOrNoEnum.YES.getCode().equals(param.getIsTest()) && StrUtil.isNotBlank(param.getTestUserId())) {
            try {
                UserEsEntity testUser = userEsService.findById(Long.parseLong(param.getTestUserId().trim()));
                if (testUser == null || StrUtil.isBlank(testUser.getFcmToken())) {
                    return List.of();
                }
                return List.of(testUser);
            } catch (NumberFormatException e) {
                log.warn("[push-user] testUserId invalid: {}", param.getTestUserId());
                return List.of();
            }
        }
        if (StrUtil.isBlank(param.getQueueKey())) {
            return List.of();
        }

        int pageSize = param.getPageSize() > 0 ? param.getPageSize() : 1000;
        long start = Math.max(param.getStart(), 0L);
        List<UserEsEntity> result = new ArrayList<>(pageSize);
        try {
            RList<String> list = RedisUtils.getClient().getList(param.getQueueKey());
            long end = start + pageSize;
            while (true) {
                List<String> jsonList = list.range((int) start, (int) (end - 1));
                if (CollUtil.isEmpty(jsonList)) {
                    break;
                }
                long nextStart = start;
                for (String json : jsonList) {
                    nextStart++;
                    if (StrUtil.isBlank(json)) {
                        continue;
                    }
                    UserEsEntity user = JsonUtils.parseObjectNotThrow(json, UserEsEntity.class);
                    if (isFiltered(user, param)) {
                        continue;
                    }
                    result.add(user);
                    if (result.size() >= pageSize) {
                        param.setStart(nextStart);
                        return result;
                    }
                }
                start = end;
                end += pageSize;
            }
            param.setStart(start);
        } catch (Exception e) {
            log.error("[push-user] queryTargetUsers error queueKey={}", param.getQueueKey(), e);
        }
        return result;
    }

    private boolean isFiltered(UserEsEntity user, UserQueryRedisReq param) {
        if (user == null || StrUtil.isBlank(user.getFcmToken())) {
            return true;
        }
        long appVersion = PushUtils.parseAppVersion(user.getAppVersion());
        if (param.getMinVersion() != null && param.getMinVersion() > 0 && appVersion < param.getMinVersion()) {
            return true;
        }
        if (param.getMaxVersion() != null && param.getMaxVersion() > 0 && appVersion >= param.getMaxVersion()) {
            return true;
        }
        if (param.getMinLastTime() != null && param.getMinLastTime() > 0
            && (user.getLastTime() == null || user.getLastTime() < param.getMinLastTime())) {
            return true;
        }
        if (param.getMaxLastTime() != null && param.getMaxLastTime() > 0
            && (user.getLastTime() == null || user.getLastTime() > param.getMaxLastTime())) {
            return true;
        }

        ZoneId zone = resolveZone(user.getTimeZone());
        int hour = ZonedDateTime.ofInstant(Instant.now(), zone).getHour();
        if (CollUtil.isNotEmpty(param.getAssignHours()) && !param.getAssignHours().contains(hour)) {
            return true;
        }
        if (param.getBeginHour() != null && param.getEndHour() != null
            && (param.getBeginHour() > 0 || param.getEndHour() > 0)
            && (hour < param.getBeginHour() || hour > param.getEndHour())) {
            return true;
        }
        return false;
    }

    private static ZoneId resolveZone(String timeZone) {
        if (StrUtil.isBlank(timeZone)) {
            return ZoneId.of("UTC");
        }
        try {
            String tz = timeZone.trim();
            if (tz.startsWith("GMT") || tz.startsWith("UTC")) {
                return ZoneId.of(tz);
            }
            return ZoneId.of(tz);
        } catch (Exception e) {
            return ZoneId.of("UTC");
        }
    }

    private static String pkgPointerKey(String packageId) {
        return String.format(RedisConstant.PUSH_USER_PKG_KEY, packageId);
    }
}
