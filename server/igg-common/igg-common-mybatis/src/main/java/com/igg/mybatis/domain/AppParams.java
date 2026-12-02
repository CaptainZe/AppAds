package com.igg.mybatis.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.igg.mybatis.core.domain.BizEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * APP客户端参数 biz_app_params
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_app_params")
public class AppParams extends BizEntity {

    @Schema(name = "package_id", description = "归属分包")
    private String packageId;

    @Schema(name = "config", description = "配置内容(JSON数组)")
    private String config;

    @Schema(name = "operator", description = "最后操作人")
    private String operator;
}
