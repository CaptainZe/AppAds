package com.igg.push.manager;

import com.igg.common.core.domain.push.PushMessage;
import com.igg.push.constant.BaseConstant;
import com.igg.push.service.FirebaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * FCM send facade used by MessageRunner.
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class FcmMessageManager {

    private final FirebaseService firebaseService;

    public void sendMessage(PushMessage pushMessage) {
        try {
            firebaseService.notification(pushMessage);
        } catch (Exception e) {
            log.error("{}:sendMessage failed:{}", pushMessage.getRequestId(), e.getMessage());
        }
    }

    public void sendMultiMessage(PushMessage model) {
        try {
            firebaseService.messageToMultiple(model);
        } catch (Exception e) {
            log.error("{}:sendMultiMessage failed:{}", model.getRequestId(), e.getMessage());
        }
    }

    public void sendTopic(PushMessage model) {
        try {
            if (StringUtils.isNotBlank(model.getTopicCondition())) {
                firebaseService.topicCondition(model.getPackageId(), model.getTopicCondition(),
                        model.getTitle(), model.getBody(), model.getData());
            } else {
                firebaseService.topic(model.getPackageId(), model.getTopic(),
                        model.getTitle(), model.getBody(), model.getData());
            }
        } catch (Exception e) {
            log.error("{}:sendTopic failed:{}", model.getRequestId(), e.getMessage());
        }
    }

    /**
     * Consume path entry: dispatch by pushType.
     */
    @Async
    public void sendMessageFromMQ(PushMessage pushMessage) {
        long cost = System.currentTimeMillis();
        if (BaseConstant.MSG_PUSH_TYPE_SINGLE.equals(pushMessage.getPushType())) {
            sendMessage(pushMessage);
        } else if (BaseConstant.MSG_PUSH_TYPE_MULTI.equals(pushMessage.getPushType())) {
            sendMultiMessage(pushMessage);
        } else if (BaseConstant.MSG_PUSH_TYPE_TOPIC.equals(pushMessage.getPushType())) {
            sendTopic(pushMessage);
        } else {
            log.warn("{}: unknown pushType:{}", pushMessage.getRequestId(), pushMessage.getPushType());
        }
        log.info("{} -- {}ms", Thread.currentThread().getName(), System.currentTimeMillis() - cost);
    }
}
