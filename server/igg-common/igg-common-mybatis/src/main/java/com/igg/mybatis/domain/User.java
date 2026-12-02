package com.igg.mybatis.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户表 biz_user（无 create_time/update_time）
 */
@Data
@TableName("biz_user")
public class User {

    @TableId
    @Schema(name = "id", description = "用户ID")
    private Long id;

    @Schema(name = "user_type", description = "用户类型")
    private Integer userType;

    @Schema(name = "account_type", description = "账号类型")
    private Integer accountType;

    @Schema(name = "device_id", description = "设备ID")
    private String deviceId;

    @Schema(name = "package_name", description = "壳包名")
    private String packageName;

    @Schema(name = "platform", description = "平台")
    private Integer platform;

    @Schema(name = "join_ip", description = "加入时IP")
    private String joinIp;

    @Schema(name = "last_ip", description = "上次使用IP")
    private String lastIp;

    @Schema(name = "join_country", description = "加入时国家码")
    private String joinCountry;

    @Schema(name = "last_country", description = "上次使用国家码")
    private String lastCountry;

    @Schema(name = "city", description = "所在城市")
    private String city;

    @Schema(name = "join_time", description = "加入时间(秒)")
    private Long joinTime;

    @Schema(name = "last_time", description = "上次使用时间(秒)")
    private Long lastTime;

    @Schema(name = "app_lang", description = "用户语言")
    private String appLang;

    @Schema(name = "sys_lang", description = "系统语言")
    private String sysLang;

    @Schema(name = "app_version", description = "当前版本")
    private String appVersion;

    @Schema(name = "sys_version", description = "操作系统版本")
    private String sysVersion;

    @Schema(name = "version_name", description = "对外版本号")
    private String versionName;

    @Schema(name = "device_model", description = "设备名称")
    private String deviceModel;

    @Schema(name = "channel", description = "下载渠道")
    private String channel;

    @Schema(name = "guid", description = "google广告id")
    private String guid;

    @Schema(name = "lat", description = "纬度")
    private String lat;

    @Schema(name = "lon", description = "经度")
    private String lon;

    @Schema(name = "time_zone", description = "时区")
    private String timeZone;

    @Schema(name = "fcm_token", description = "FCM token")
    private String fcmToken;

    @Schema(name = "account_id", description = "最后一次登录账号id")
    private String accountId;
}
