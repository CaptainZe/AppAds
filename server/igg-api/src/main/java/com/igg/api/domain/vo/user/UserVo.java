package com.igg.api.domain.vo.user;

import com.igg.mybatis.domain.User;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户信息
 */
@Data
@Schema(description = "用户信息")
@AutoMapper(target = User.class)
public class UserVo {

    @Schema(description = "用户ID", name = "id")
    private Long id;

    @Schema(description = "用户类型", name = "user_type")
    private Integer userType;

    @Schema(description = "账号类型", name = "account_type")
    private Integer accountType;

    @Schema(description = "设备ID", name = "device_id")
    private String deviceId;

    @Schema(description = "注册国家", name = "join_country")
    private String joinCountry;

    @Schema(description = "最近活跃国家", name = "last_country")
    private String lastCountry;

    @Schema(description = "城市", name = "city")
    private String city;

    @Schema(description = "注册时间(秒)", name = "join_time")
    private Long joinTime;

    @Schema(description = "最近活跃时间(秒)", name = "last_time")
    private Long lastTime;

    @Schema(description = "APP语言", name = "app_lang")
    private String appLang;

    @Schema(description = "纬度", name = "lat")
    private String lat;

    @Schema(description = "经度", name = "lon")
    private String lon;

    @Schema(description = "时区", name = "time_zone")
    private String timeZone;

    @Schema(description = "第三方账号ID", name = "account_id")
    private String accountId;

    @Schema(description = "是否新用户", name = "is_new_user")
    private Integer isNewUser;
}
