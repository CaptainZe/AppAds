package com.igg.mybatis.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.igg.mybatis.core.domain.BizEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 凭证管理 biz_cert
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_cert")
public class Cert extends BizEntity {

    @Schema(name = "cert_type", description = "凭证类型，1-OSS，2-推送(FCM/APNS)")
    private Integer certType;

    @Schema(name = "cert_key", description = "凭证 key，唯一")
    private String certKey;

    @Schema(name = "cert_content", description = "凭证内容")
    private String certContent;

    @Version
    @Schema(name = "version", description = "版本号")
    private Integer version;
}
