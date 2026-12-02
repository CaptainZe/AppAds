package com.igg.admin.domain.bo.user;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户查询 biz_user / ES
 */
@Data
public class UserQueryBo {

    @Schema(name = "id", description = "用户ID")
    private String id;

    @Schema(name = "packageName", description = "壳包名")
    private String packageName;

    @Schema(name = "deviceId", description = "设备id")
    private String deviceId;

    @Schema(name = "join_country", description = "注册国家")
    private String joinCountry;

    @Schema(name = "last_country", description = "活跃国家")
    private String lastCountry;

    @Schema(name = "appVersion", description = "版本号")
    private String appVersion;

    @Schema(name = "user_type", description = "用户类型")
    private Integer userType;

    @Schema(name = "account_type", description = "账号类型")
    private Integer accountType;

    @Schema(name = "platform", description = "平台")
    private Integer platform;

    @Schema(name = "haveToken", description = "存在token")
    private Integer haveToken;

    @Schema(name = "fcmToken", description = "FCM令牌")
    private String fcmToken;

    @Schema(name = "accountId", description = "第三方账号")
    private String accountId;

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Map<String, Object> params = new HashMap<>();
}
