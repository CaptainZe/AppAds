package com.igg.api.scheduler.base;

import cn.hutool.core.util.StrUtil;
import com.igg.api.service.user.UserService;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.utils.EnvUtils;
import com.igg.mybatis.domain.User;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RDeque;
import org.redisson.api.RedissonClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * 消费无效推送 token 队列并清库。
 * <p>
 * 队列格式（与 igg-push 一致）：{@code packageId|deviceId|uin|token}
 */
@RequiredArgsConstructor
@Component
@Slf4j
public class InvalidPushTokenScheduler {

    @Resource(name = "redisQueue")
    private RedissonClient redissonClient;
    private final UserService userService;

    @Scheduled(cron = "0 */1 * * * ?")
    public void invalidPushToken() {
        if (EnvUtils.isDebug()) {
            return;
        }

        RDeque<String> deque = redissonClient.getDeque(RedisConstant.INVALID_DEVICE_LIST_KEY);
        long length = deque.size();
        if (length == 0) {
            return;
        }
        log.info("invalidPushToken: llen({})={}", RedisConstant.INVALID_DEVICE_LIST_KEY, length);

        int doCount = 0;
        while (true) {
            String value = deque.pollLast();
            if (StrUtil.isBlank(value)) {
                break;
            }
            log.info("invalidPushToken: value={}", value);
            String[] infoArray = value.split("\\|");
            if (infoArray.length < 3) {
                log.info("invalidPushToken: badInfo {} format error.", value);
                continue;
            }

            String packageId = infoArray[0];
            String deviceId = infoArray[1];
            Long userId;
            try {
                userId = Long.valueOf(infoArray[2]);
            } catch (NumberFormatException e) {
                log.info("invalidPushToken: badInfo {} userId parse error.", value);
                continue;
            }

            User user = userService.getUserInfo(userId);
            if (infoArray.length >= 4) {
                String badToken = infoArray[3];
                if (user != null) {
                    if (StrUtil.isBlank(user.getFcmToken())) {
                        continue;
                    }
                    if (!badToken.equals(user.getFcmToken())) {
                        log.error("invalidPushToken: 用户 {} 当前最新令牌与无效令牌不一致，跳过。当前: {}, 无效: {}",
                                userId, user.getFcmToken(), badToken);
                        continue;
                    }
                }
            }

            String lockKey = String.format(RedisConstant.INVALID_USER_TOKEN_LOCK_KEY, userId);
            if (!redissonClient.getBucket(lockKey).setIfAbsent("1", Duration.ofSeconds(600))) {
                continue;
            }

            userService.deleteFcmToken(userId);
            doCount++;
            log.info("invalidPushToken: userId:{}, packageId {}, deviceId:{}", userId, packageId, deviceId);

            if (doCount >= 1000) {
                break;
            }
        }
        log.info("invalidPushToken: doCount={}", doCount);
    }
}
