package com.igg.redis.utils;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.igg.common.core.constant.CacheConstants;
import com.igg.common.core.utils.EnvUtils;
import com.igg.common.core.utils.IcMsgSendUtil;
import com.igg.common.core.utils.ip.IPUtils;
import com.igg.redis.config.properties.IcProperties;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * IC 消息通知，通知到群/討論組
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ICMessageUtils {
    private final IcProperties icProperties;   // 项目id，各个项目自行定义
    @Resource(name = "redisCached")
    private RedissonClient redissonClient;

    private void send(String roomId, List<String> atList, String content) {
        // AppAds: IC disabled — log only (no IcMsgSendUtil)
        log.warn("[IC-disabled] roomId={} atList={} content={}", roomId, atList, content);
    }

    private static void sendMessage(String roomId, List<String> atList, String content) {
        if (content.length() > 2500) {
            content = content.substring(0, 2500); // 长度控制
        }

        int retry = 0;  // 重试2次
        while (++retry < 3) {
            IcMsgSendUtil.MessageResult messageResult = IcMsgSendUtil.send(roomId, atList, content);
            if (Integer.valueOf(0).equals(messageResult.getCode())) {
                log.info("[{}] send IC Message ok, content:{}", retry, content);
                break;
            } else {
                log.error("[{}] send IC Message fail, code:{}, message:{}", retry, messageResult.getCode(), messageResult.getMsg());
            }
        }
    }

    @Async
    public void asyncSendDefUserAndRoom(String content) {
        List<String> atList = new ArrayList<>();
        atList.add(icProperties.getUserId());
        send(icProperties.getRoomId(), atList, content);
    }

    @Async
    public void asyncSendByUserAndRoom(String roomId, String atUser, String content) {
        List<String> atList = new ArrayList<>();
        if (StrUtil.isBlank(atUser)) {
            atList.add(icProperties.getUserId());
        } else {
            atList.add(atUser);
        }
        send(roomId, atList, content);
    }

    @Async
    public void asyncSendDefAll(String content) {
        List<String> atList = new ArrayList<>();
        atList.add("all");
        send(icProperties.getRoomId(), atList, content);
    }

    @Async
    public void asyncSendRoomAll(String roomId, String content) {
        List<String> atList = new ArrayList<>();
        atList.add("all");
        send(roomId, atList, content);
    }
}
