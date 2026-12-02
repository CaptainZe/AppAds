package com.igg.api.domain.vo.push;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PushToolResultVo {

    private String action;
    private String packageId;
    private Long userId;
    private Long count;
    private String message;
}
