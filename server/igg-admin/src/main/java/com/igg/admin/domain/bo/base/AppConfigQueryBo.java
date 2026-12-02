package com.igg.admin.domain.bo.base;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * APP 参数配置查询
 */
@Data
public class AppConfigQueryBo {

    @Schema(name = "package_id", description = "分包逻辑ID")
    private String packageId;

    @Schema(name = "type", description = "类型")
    private Integer type;

    @Schema(name = "config_key", description = "参数配置属性标识")
    private String configKey;

    @Schema(name = "config_remark", description = "参数配置说明")
    private String configRemark;

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Map<String, Object> params = new HashMap<>();
}
