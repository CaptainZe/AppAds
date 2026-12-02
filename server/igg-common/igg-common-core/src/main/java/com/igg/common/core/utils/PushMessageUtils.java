package com.igg.common.core.utils;

import com.igg.common.core.domain.push.PushMessage;
import com.igg.common.core.enums.PlatformEnum;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.UUID;

/**
 * Factory helpers for building {@link PushMessage} shells used by producers / PushManager.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PushMessageUtils {

    public static final String MSG_CHANNEL_FCM = "FCM";
    public static final String MSG_CHANNEL_APNS = "APNS";

    public static final String MSG_PUSH_TYPE_SINGLE = "single";
    public static final String MSG_PUSH_TYPE_MULTI = "multi";
    public static final String MSG_PUSH_TYPE_TOPIC = "topic";

    public static final String MSG_TYPE_NOTIFICATION = "notification";
    public static final String MSG_TYPE_TRANSMISSION = "transmission";

    /** Align with igg-push BaseConstant business types */
    public static final String PUSH_MSG_TRANSMISSION = "20000";
    public static final String PUSH_MSG_NOTICE = "20001";
    public static final String PUSH_MSG_EVENT = "20002";
    public static final String PUSH_MSG_PAGE = "20003";

    public static final String PUSH_COMMON_TYPE = "server_push_type";
    public static final String PUSH_COMMON_SERVER_TIME = "server_push_timestamp";

    public static PushMessage genApnsPushMessage(String packageId, String msgType) {
        return genPushMessage(packageId, msgType, PlatformEnum.IOS.getCode());
    }

    public static PushMessage genFcmPushMessage(String packageId, String msgType) {
        return genPushMessage(packageId, msgType, PlatformEnum.ANDROID.getCode());
    }

    public static PushMessage genPushMessage(String packageId, String msgType, int platform) {
        PushMessage message = newShell(packageId, platform);
        message.setMsgType(StringUtils.isNotBlank(msgType) ? msgType : MSG_TYPE_NOTIFICATION);
        return message;
    }

    /**
     * Build by notice / business type code (maps onto data.server_push_type).
     */
    public static PushMessage genPushMessage(String packageId, int noticeType, int platform) {
        PushMessage message = newShell(packageId, platform);
        message.setMsgType(MSG_TYPE_NOTIFICATION);
        if (message.getData() == null) {
            message.setData(new HashMap<>(4));
        }
        message.getData().put(PUSH_COMMON_TYPE, String.valueOf(noticeType));
        message.getData().put(PUSH_COMMON_SERVER_TIME, String.valueOf(System.currentTimeMillis()));
        return message;
    }

    private static PushMessage newShell(String packageId, int platform) {
        PushMessage message = new PushMessage();
        message.setPackageId(packageId);
        message.setChannel(resolveChannel(platform));
        message.setPushType(MSG_PUSH_TYPE_SINGLE);
        message.setMsgType(MSG_TYPE_NOTIFICATION);
        message.setTtl(6L * 3600 * 1000);
        message.setPriorityType("high");
        message.setRequestId(UUID.randomUUID().toString().replace("-", ""));
        message.setTimestamp(System.currentTimeMillis());
        message.setIgnoreDelay(0);
        message.setData(new HashMap<>(4));
        return message;
    }

    private static String resolveChannel(int platform) {
        if (platform == PlatformEnum.IOS.getCode()) {
            return MSG_CHANNEL_APNS;
        }
        return MSG_CHANNEL_FCM;
    }
}
