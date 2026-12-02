package com.igg.api.domain.vo.push;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class PushToolQueueVo {

    /** 全局：业务事件队列 push_notice_event_list */
    private Long noticeEventLen;

    /** 全局：设备推送队列 push_message_list */
    private Long pushMessageLen;

    /** 各应用包用户待推队列长度 */
    private List<PushToolUserQueueItemVo> userQueues;
}
