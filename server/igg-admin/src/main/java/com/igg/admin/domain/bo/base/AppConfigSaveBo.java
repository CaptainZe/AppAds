package com.igg.admin.domain.bo.base;

import com.igg.mybatis.domain.AppConfig;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * APP 参数配置新增
 */
@Data
@AutoMapper(target = AppConfig.class, reverseConvertGenerate = false)
public class AppConfigSaveBo {

    @NotBlank(message = "分包逻辑ID不能为空")
    @Schema(name = "package_id", description = "分包逻辑ID")
    private String packageId;

    @NotNull(message = "类型不能为空")
    @Schema(name = "type", description = "类型")
    private Integer type;

    @NotBlank(message = "参数配置属性标识不能为空")
    @Schema(name = "config_key", description = "参数配置属性标识")
    private String configKey;

    @NotBlank(message = "参数配置属性值不能为空")
    @Schema(name = "config_value", description = "参数配置属性值")
    private String configValue;

    @NotBlank(message = "参数配置说明不能为空")
    @Schema(name = "config_remark", description = "参数配置说明")
    private String configRemark;
}
