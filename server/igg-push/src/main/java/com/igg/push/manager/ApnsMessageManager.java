package com.igg.push.manager;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.domain.push.PushMessage;
import com.igg.common.core.domain.push.SimpleUserInfo;
import com.igg.common.core.utils.EnvUtils;
import com.igg.push.constant.BaseConstant;
import com.igg.push.service.IOSPushService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RAtomicLong;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * APNS send facade used by MessageRunner（payload 对齐 AVM）。
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class ApnsMessageManager {

    private final IOSPushService iosPushService;

    @Resource(name = "redisQueue")
    private RedissonClient redissonClient;

    public String genActivePayload(PushMessage messageModel) throws Exception {
        Map<String, Object> aps = new HashMap<>();
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> root = new HashMap<>();

        Map<String, Object> alter = new HashMap<>();
        alter.put("title", messageModel.getTitle());
        alter.put("body", messageModel.getBody());

        Map<String, Object> contentState = new HashMap<>();
        contentState.put("type", 1);
        contentState.put("date_time", System.currentTimeMillis());
        contentState.put("last_time_record_str", System.currentTimeMillis() + "");
        contentState.put("right_val_str", "right_val_str123");
        contentState.put("center_str", "center_str123");
        contentState.put("emoji", "\uD83D\uDE01");

        aps.put("timestamp", System.currentTimeMillis() / 1000);
        aps.put("event", "update");
        aps.put("content-state", contentState);
        aps.put("alert", alter);
        root.put("aps", aps);
        if (messageModel.getData() != null) {
            root.putAll(messageModel.getData());
        }
        return mapper.writeValueAsString(root);
    }

    /**
     * 单用户 / 默认 payload（取 simpleUserInfoList[0] 计 badge）。
     */
    public String genPayload(PushMessage messageModel) throws Exception {
        if (messageModel.getIsActive() != null && messageModel.getIsActive().equals(1)) {
            return genActivePayload(messageModel);
        }
        SimpleUserInfo first = null;
        if (messageModel.getSimpleUserInfoList() != null && !messageModel.getSimpleUserInfoList().isEmpty()) {
            first = messageModel.getSimpleUserInfoList().getFirst();
        }
        boolean incrBadge = first != null
                && first.getUin() != null
                && first.getUin() > 0
                && messageModel.getSimpleUserInfoList().size() == 1;
        return buildPayload(messageModel, first, incrBadge, 0);
    }

    /**
     * 多 token 时按用户生成 payload（每人独立 badge）。
     */
    public String genPayload(PushMessage messageModel, SimpleUserInfo simpleUserInfo, int index) {
        if (messageModel == null || simpleUserInfo == null) {
            return null;
        }
        try {
            if (messageModel.getIsActive() != null && messageModel.getIsActive().equals(1)) {
                return genActivePayload(messageModel);
            }
            boolean incrBadge = simpleUserInfo.getUin() != null && simpleUserInfo.getUin() > 0;
            return buildPayload(messageModel, simpleUserInfo, incrBadge, index);
        } catch (Exception e) {
            log.error("genPayload error, requestId:{}, msg:{}", messageModel.getRequestId(), e.getMessage());
            return null;
        }
    }

    private String buildPayload(PushMessage messageModel, SimpleUserInfo simpleUserInfo,
                                boolean incrBadge, int index) throws Exception {
        Map<String, Object> aps = new HashMap<>();
        Map<String, Object> root = new HashMap<>();
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> alter = new HashMap<>();

        boolean silent = Boolean.TRUE.equals(messageModel.getContentAvailable())
                || (messageModel.getData() != null && messageModel.getData().containsKey("content-available"));

        if (silent) {
            root.put("apns-priority", 5);
            aps.put("content-available", 1);
            if (messageModel.getData() != null) {
                root.putAll(messageModel.getData());
            }
        } else {
            long badge = 1L;
            if (incrBadge && simpleUserInfo != null && simpleUserInfo.getUin() != null) {
                badge = nextBadge(simpleUserInfo.getUin());
                if (!EnvUtils.isProd()) {
                    log.info("apns push, genPayload, requestId:{}, uin:{}, badge:{}, index:{}",
                            messageModel.getRequestId(), simpleUserInfo.getUin(), badge, index);
                }
            }

            alter.put("title", messageModel.getTitle());
            alter.put("body", messageModel.getBody());
            aps.put("mutable-content", 1);
            aps.put("badge", (int) badge);
            if (StringUtils.isNotEmpty(messageModel.getSound())) {
                aps.put("sound", messageModel.getSound());
            }
            if (StringUtils.isNotEmpty(messageModel.getThreadId())) {
                aps.put("thread-id", messageModel.getThreadId());
            }
            if (StringUtils.isNotEmpty(messageModel.getImgUrl())) {
                root.put("image", messageModel.getImgUrl());
            }
            if (messageModel.getData() != null) {
                root.putAll(messageModel.getData());
            }
            if (StringUtils.isNotBlank(messageModel.getInterruptionLevel())) {
                aps.put("interruption-level", "time-sensitive");
            }
        }

        aps.put("alert", alter);
        root.put("aps", aps);
        return mapper.writeValueAsString(root);
    }

    private long nextBadge(int uin) {
        String cacheKey = String.format(RedisConstant.APNS_BADGE_KEY, uin);
        RAtomicLong atomic = redissonClient.getAtomicLong(cacheKey);
        long badge = atomic.incrementAndGet();
        if (badge > 99L) {
            badge = 99L;
        }
        atomic.expire(Duration.ofDays(1));
        return badge;
    }

    public void sendMessage(PushMessage messageModel) {
        try {
            iosPushService.push(messageModel);
        } catch (Exception e) {
            log.error("{}:sendMessage fail:{}", messageModel.getRequestId(), e.getMessage());
        }
    }

    public void sendMultiMessage(PushMessage messageModel) {
        try {
            iosPushService.push(messageModel);
        } catch (Exception e) {
            log.error("{}:sendMultiMessage fail:{}", messageModel.getRequestId(), e.getMessage());
        }
    }

    public void sendMessageFromMQ(PushMessage messageModel) {
        long cost = System.currentTimeMillis();
        if (BaseConstant.MSG_PUSH_TYPE_SINGLE.equals(messageModel.getPushType())) {
            sendMessage(messageModel);
        } else if (BaseConstant.MSG_PUSH_TYPE_MULTI.equals(messageModel.getPushType())) {
            sendMultiMessage(messageModel);
        }
        log.info("{}--{}", Thread.currentThread().getName(), System.currentTimeMillis() - cost);
    }
}
