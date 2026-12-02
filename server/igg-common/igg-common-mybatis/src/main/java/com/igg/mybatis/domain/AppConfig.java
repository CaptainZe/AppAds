package com.igg.mybatis.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.igg.mybatis.core.domain.BizEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * APP参数配置 biz_app_config
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_app_config")
public class AppConfig extends BizEntity {

    @Schema(name = "package_id", description = "归属分包")
    private String packageId;

    @Schema(name = "type", description = "类型，1-后端，2-前端")
    private Integer type;

    @Schema(name = "config_key", description = "参数配置属性标识")
    private String configKey;

    @Schema(name = "config_value", description = "参数配置属性值")
    private String configValue;

    @Schema(name = "config_remark", description = "参数配置说明")
    private String configRemark;
}
