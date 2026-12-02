package com.igg.admin.domain.bo.push;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * 推送任务查询
 */
@Data
public class NoticeConfQueryBo {

    @Schema(description = "归属包")
    private String packageId;

    @Schema(description = "状态：1启用 0停用")
    private Integer status;

    @Schema(description = "推送数据类型")
    private Integer pushDataType;

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Map<String, Object> params = new HashMap<>();
}
