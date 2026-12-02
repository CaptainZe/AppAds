package com.igg.api.domain.vo.push;

import lombok.Data;

/**
 * 单次业务推送上下文
 */
@Data
public class PushContext {

    private String packageId;
    private String gcsDomain;
    private long targetUserSize;
    private String msgType;
    private String msgChannel;
    private Integer sendInterval;
    private Integer noticeType;
    private Integer pushDataType;
}
