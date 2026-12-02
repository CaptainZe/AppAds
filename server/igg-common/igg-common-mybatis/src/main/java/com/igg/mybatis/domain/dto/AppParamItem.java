package com.igg.mybatis.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 客户端参数项（存于 biz_app_params.config JSON 数组）
 */
@Data
public class AppParamItem {

    @Schema(description = "参数key")
    private String key;

    @Schema(description = "参数值")
    private String value;

    @Schema(description = "备注")
    private String remark;
}
