package com.igg.admin.domain.bo.base;

import com.igg.mybatis.domain.PackageConfig;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@AutoMapper(target = PackageConfig.class, reverseConvertGenerate = false)
public class PackageConfigEditBo {
    @NotNull(message = "id required")
    @Schema(name = "id", description = "id")
    private Long id;
    @NotNull(message = "platform required")
    @Schema(name = "platform", description = "platform")
    private Integer platform;
    @NotBlank(message = "packageName required")
    @Schema(name = "package_name", description = "package name")
    private String packageName;
    @NotBlank(message = "packageId required")
    @Schema(name = "package_id", description = "package id")
    private String packageId;
    @NotBlank(message = "packageAlias required")
    @Schema(name = "package_alias", description = "package alias")
    private String packageAlias;
    @NotBlank(message = "defaultCountry required")
    @Schema(name = "default_country", description = "default country")
    private String defaultCountry;
    @NotBlank(message = "country required")
    @Schema(name = "country", description = "country list")
    private String country;
    @NotBlank(message = "serverKey required")
    @Schema(name = "server_key", description = "server key")
    private String serverKey;
    @Schema(name = "data_id", description = "data id")
    private Integer dataId;
    @Schema(name = "data_key", description = "data key")
    private String dataKey;
    @Schema(name = "data_url", description = "data url")
    private String dataUrl;
    @Schema(name = "gcs_domain", description = "gcs domain")
    private String gcsDomain;
    @Schema(name = "push_cert_key", description = "推送凭证key，关联 biz_cert.cert_key")
    private String pushCertKey;
    @Schema(name = "apns_team_id", description = "APNS Team ID（iOS）")
    private String apnsTeamId;
    @Schema(name = "apns_bundle_id", description = "APNS Bundle ID / topic（iOS）")
    private String apnsBundleId;
    @Schema(name = "apns_key_id", description = "APNS Key ID（iOS）")
    private String apnsKeyId;
    @NotNull(message = "status required")
    @Schema(name = "status", description = "status")
    private Integer status;
}