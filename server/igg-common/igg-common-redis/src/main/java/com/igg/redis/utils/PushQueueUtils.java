package com.igg.redis.utils;

import com.igg.common.core.domain.push.PushMessage;
import com.igg.common.core.utils.JsonUtils;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Enqueue push payloads for igg-push {@code MessageRunner} consumption.
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PushQueueUtils {

    /**
     * Redis blocking-queue key consumed by igg-push MessageRunner.
     */
    public static final String PUSH_MESSAGE_LIST_KEY = "push_message_list";

    /**
     * Serialize and offer a push message onto the Redis blocking queue.
     */
    public static boolean sendPush(PushMessage pushMessage) {
        if (pushMessage == null) {
            log.warn("sendPush skipped: pushMessage is null");
            return false;
        }
        if (pushMessage.getTimestamp() == null || pushMessage.getTimestamp() == 0L) {
            pushMessage.setTimestamp(System.currentTimeMillis());
        }
        String json = JsonUtils.toJsonString(pushMessage);
        boolean ok = QueueUtils.addQueueObject(PUSH_MESSAGE_LIST_KEY, json);
        if (!ok) {
            log.error("sendPush offer failed, packageId:{}, requestId:{}",
                pushMessage.getPackageId(), pushMessage.getRequestId());
        }
        return ok;
    }
}
