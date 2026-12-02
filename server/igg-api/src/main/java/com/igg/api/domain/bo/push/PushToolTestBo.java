package com.igg.api.domain.bo.push;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PushToolTestBo {

    @NotNull(message = "userId 不能为空")
    private Long userId;

    /** 业务推送类型（字典 push_data_type） */
    @NotNull(message = "pushDataType 不能为空")
    private Integer pushDataType;

    /**
     * 通知方式（字典 push_notice_type）；默认通知
     */
    private Integer noticeType;
}
