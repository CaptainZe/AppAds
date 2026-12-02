package com.igg.push.manager;

import com.igg.common.core.domain.push.PushMessage;
import com.igg.common.core.utils.PushMessageUtils;
import com.igg.redis.utils.PushQueueUtils;
import org.springframework.stereotype.Component;

/**
 * Compatibility facade for push message creation and queue publishing.
 */
@Component
public class PushManager {

    public PushMessage genApnsPushMessage(String packageId, String msgType) {
        return PushMessageUtils.genApnsPushMessage(packageId, msgType);
    }

    public PushMessage genFcmPushMessage(String packageId, String msgType) {
        return PushMessageUtils.genFcmPushMessage(packageId, msgType);
    }

    public PushMessage genPushMessage(String packageId, String msgType, int platform) {
        return PushMessageUtils.genPushMessage(packageId, msgType, platform);
    }

    public PushMessage genPushMessage(String packageId, int noticeType, int platform) {
        return PushMessageUtils.genPushMessage(packageId, noticeType, platform);
    }

    public void sendPush(PushMessage pushMessage) {
        PushQueueUtils.sendPush(pushMessage);
    }
}
