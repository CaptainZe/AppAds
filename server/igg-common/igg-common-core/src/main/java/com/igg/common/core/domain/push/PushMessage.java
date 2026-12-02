package com.igg.common.core.domain.push;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * Push payload exchanged between producers and igg-push consumers via Redis queue.
 */
@Data
public class PushMessage implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Package id */
    private String packageId;

    /** Notification title */
    private String title;

    /** Notification body */
    private String body;

    /** Optional image URL */
    private String imgUrl;

    /** Device tokens */
    private List<String> tokenList;

    /** Per-token user snapshots (index-aligned with tokenList when present) */
    private List<SimpleUserInfo> simpleUserInfoList;

    /** Custom data payload */
    private Map<String, String> data;

    /**
     * Channel: FCM / APNS
     */
    private String channel;

    /**
     * Push type: single / multi / topic
     */
    private String pushType;

    /**
     * Message type: notification / transmission
     */
    private String msgType;

    /** Android TTL (ms) */
    private long ttl;

    /** Android priority: high / normal */
    private String priorityType;

    /** FCM topic */
    private String topic;

    /** FCM topic condition */
    private String topicCondition;

    /** APNS collapse id */
    private String collapseId;

    /** APNS sound */
    private String sound;

    /** APNS thread-id */
    private String threadId;

    /**
     * APNS content-available：true 表示静默推送（与 data 中 content-available 等效）。
     */
    private Boolean contentAvailable;

    /**
     * 非空则写入 aps interruption-level=time-sensitive（免打扰仍可送达）。
     */
    private String interruptionLevel;

    /** 1 = Live Activity style payload */
    private Integer isActive;

    /** Task id (for stats / tracing) */
    private String taskId;

    /** Request id (for logging) */
    private String requestId;

    /** Enqueue timestamp (ms); used for delay detection */
    private Long timestamp;

    /**
     * When delay exceeds threshold: 0 = drop, non-zero = still send
     */
    private int ignoreDelay;

    /**
     * 是否上报：0=不上报，1=上报；null 时按 data 关键字段判断。
     */
    private Integer reportFlag;

    /**
     * 对齐 AVM：明确不上报，或缺少 push_type/push_id/notice_type 时不上报。
     */
    @JsonIgnore
    public boolean needReport() {
        if (Integer.valueOf(0).equals(reportFlag)) {
            return false;
        }
        if (data == null || data.isEmpty()) {
            return false;
        }
        if (StringUtils.isBlank(packageId)
                || StringUtils.isBlank(data.get("push_type"))
                || StringUtils.isBlank(data.get("push_id"))
                || StringUtils.isBlank(data.get("notice_type"))) {
            return false;
        }
        return true;
    }
}
