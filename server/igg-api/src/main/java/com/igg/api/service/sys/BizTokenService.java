package com.igg.api.service.sys;

import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.utils.EnvUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class BizTokenService {
    @Resource(name = "redisSaved")
    private RedissonClient redisSaved;

    public String getToken(Long userId, String deviceId, String packageName) {
        RBucket<String> bucket = redisSaved.getBucket(String.format(RedisConstant.LOGIN_KEY, userId, deviceId, packageName));
        return bucket.get();
    }

    public void clearToken(Long userId, String deviceId, String packageName) {
        redisSaved.getBucket(String.format(RedisConstant.LOGIN_KEY, userId, deviceId, packageName)).delete();
    }

    public void setToken(Long userId, String deviceId, String packageName, String token) {
        int expired = RedisConstant.LOGIN_EXPIRE;
        if (EnvUtils.isNotProd()) {
            expired = 600;
        }
        RBucket<String> bucket = redisSaved.getBucket(String.format(RedisConstant.LOGIN_KEY, userId, deviceId, packageName));
        bucket.set(token, Duration.ofSeconds(expired));
    }
}
