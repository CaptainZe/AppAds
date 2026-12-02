package com.igg.api.domain.vo.push;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PushToolUserQueueItemVo {

    private String packageId;
    private String packageAlias;
    private Long length;
}
