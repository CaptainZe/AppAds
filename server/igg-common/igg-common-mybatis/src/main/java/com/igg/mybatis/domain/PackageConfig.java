package com.igg.mybatis.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.igg.common.core.constant.BaseConstant;
import com.igg.mybatis.core.domain.BizEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.StringUtils;

/**
 * 分包配置 biz_package_config
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_package_config")
public class PackageConfig extends BizEntity {

    @Schema(name = "platform", description = "平台")
    private Integer platform;

    @Schema(name = "package_name", description = "壳包名")
    private String packageName;

    @Schema(name = "package_id", description = "逻辑包ID")
    private String packageId;

    @Schema(name = "package_alias", description = "壳包别名")
    private String packageAlias;

    @Schema(name = "default_country", description = "默认国家")
    private String defaultCountry;

    @Schema(name = "country", description = "支持的国家列表")
    private String country;

    @Schema(name = "server_key", description = "服务端key")
    private String serverKey;

    @Schema(name = "data_id", description = "数据上报id")
    private Integer dataId;

    @Schema(name = "data_key", description = "数据上报key")
    private String dataKey;

    @Schema(name = "data_url", description = "数据上报url")
    private String dataUrl;

    @Schema(name = "gcs_domain", description = "gcs域名")
    private String gcsDomain;

    @Schema(name = "push_cert_key", description = "推送凭证key，关联 biz_cert.cert_key")
    private String pushCertKey;

    @Schema(name = "apns_team_id", description = "APNS Team ID（iOS）")
    private String apnsTeamId;

    @Schema(name = "apns_bundle_id", description = "APNS Bundle ID / topic（iOS）")
    private String apnsBundleId;

    @Schema(name = "apns_key_id", description = "APNS Key ID（iOS）")
    private String apnsKeyId;

    @Schema(name = "status", description = "状态")
    private Integer status;

    @JsonIgnore
    public String repairCountry(String userCountry) {
        if (StringUtils.isBlank(userCountry)) {
            return defaultCountry;
        }
        if (StringUtils.isNotBlank(country)) {
            if (BaseConstant.COUNTRY_ALL.equals(country)) {
                return userCountry;
            }
            if (country.contains(userCountry)) {
                return userCountry;
            }
        }
        return defaultCountry;
    }
}
