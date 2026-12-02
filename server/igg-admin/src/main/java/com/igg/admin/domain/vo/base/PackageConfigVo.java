package com.igg.admin.domain.vo.base;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.igg.excel.annotation.ExcelDictFormat;
import com.igg.excel.convert.ExcelDictConvert;
import com.igg.mybatis.domain.PackageConfig;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = PackageConfig.class)
public class PackageConfigVo implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    @ExcelProperty(value = "id")
    @Schema(name = "id", description = "id")
    private Long id;
    @ExcelProperty(value = "platform", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "client_os")
    @Schema(name = "platform", description = "platform")
    private Integer platform;
    @ExcelProperty(value = "packageName")
    @Schema(name = "package_name", description = "package name")
    private String packageName;
    @ExcelProperty(value = "packageId")
    @Schema(name = "package_id", description = "package id")
    private String packageId;
    @ExcelProperty(value = "packageAlias")
    @Schema(name = "package_alias", description = "package alias")
    private String packageAlias;
    @ExcelProperty(value = "defaultCountry", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "app_support_country")
    @Schema(name = "default_country", description = "default country")
    private String defaultCountry;
    @ExcelProperty(value = "country", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "app_support_country")
    @Schema(name = "country", description = "country list")
    private String country;
    @ExcelProperty(value = "serverKey")
    @Schema(name = "server_key", description = "server key")
    private String serverKey;
    @ExcelProperty(value = "dataId")
    @Schema(name = "data_id", description = "data id")
    private Integer dataId;
    @ExcelProperty(value = "dataKey")
    @Schema(name = "data_key", description = "data key")
    private String dataKey;
    @ExcelProperty(value = "dataUrl")
    @Schema(name = "data_url", description = "data url")
    private String dataUrl;
    @ExcelProperty(value = "gcsDomain")
    @Schema(name = "gcs_domain", description = "gcs domain")
    private String gcsDomain;
    @ExcelProperty(value = "pushCertKey")
    @Schema(name = "push_cert_key", description = "推送凭证key，关联 biz_cert.cert_key")
    private String pushCertKey;
    @ExcelProperty(value = "apnsTeamId")
    @Schema(name = "apns_team_id", description = "APNS Team ID（iOS）")
    private String apnsTeamId;
    @ExcelProperty(value = "apnsBundleId")
    @Schema(name = "apns_bundle_id", description = "APNS Bundle ID / topic（iOS）")
    private String apnsBundleId;
    @ExcelProperty(value = "apnsKeyId")
    @Schema(name = "apns_key_id", description = "APNS Key ID（iOS）")
    private String apnsKeyId;
    @ExcelProperty(value = "status", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "package_config_status")
    @Schema(name = "status", description = "status")
    private Integer status;
    @Schema(name = "create_time", description = "create time")
    private Long createTime;
    @Schema(name = "update_time", description = "update time")
    private Long updateTime;
}