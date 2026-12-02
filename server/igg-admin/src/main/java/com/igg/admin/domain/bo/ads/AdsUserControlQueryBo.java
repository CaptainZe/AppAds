package com.igg.admin.domain.bo.ads;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * 广告用户控制查询
 */
@Data
public class AdsUserControlQueryBo {

    @Schema(description = "归属包")
    private String packageId;

    @Schema(description = "状态：1启用 0停用")
    private Integer status;

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Map<String, Object> params = new HashMap<>();
}
