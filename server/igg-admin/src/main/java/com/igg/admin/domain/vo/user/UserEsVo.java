package com.igg.admin.domain.vo.user;

import com.igg.es.entity.UserEsEntity;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@AutoMapper(target = UserEsEntity.class)
public class UserEsVo {

    @Schema(description = "用户ID")
    private String id;

    @Schema(description = "用户类型")
    private Integer userType;

    @Schema(description = "账号类型")
    private Integer accountType;

    @Schema(description = "设备ID")
    private String deviceId;

    @Schema(description = "壳包名")
    private String packageName;

    @Schema(description = "逻辑包ID")
    private String packageId;

    @Schema(description = "平台")
    private Integer platform;

    @Schema(description = "注册IP")
    private String joinIp;

    @Schema(description = "活跃IP")
    private String lastIp;

    @Schema(description = "注册国家")
    private String joinCountry;

    @Schema(description = "活跃国家")
    private String lastCountry;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "注册时间")
    private Long joinTime;

    @Schema(description = "活跃时间")
    private Long lastTime;

    @Schema(description = "APP语言")
    private String appLang;

    @Schema(description = "系统语言")
    private String sysLang;

    @Schema(description = "客户端版本")
    private String appVersion;

    @Schema(description = "系统版本")
    private String sysVersion;

    @Schema(description = "对外版本号")
    private String versionName;

    @Schema(description = "设备型号")
    private String deviceModel;

    @Schema(description = "渠道")
    private String channel;

    @Schema(description = "guid")
    private String guid;

    @Schema(description = "纬度")
    private String lat;

    @Schema(description = "经度")
    private String lon;

    @Schema(description = "经纬度")
    private String location;

    @Schema(description = "时区")
    private String timeZone;

    @Schema(description = "fcmToken")
    private String fcmToken;

    @Schema(description = "第三方账号ID")
    private String accountId;

    @Schema(description = "是否有fcmToken")
    private Integer haveToken;
}
