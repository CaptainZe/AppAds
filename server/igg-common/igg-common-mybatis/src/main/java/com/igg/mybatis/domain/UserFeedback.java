package com.igg.mybatis.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户反馈 biz_user_feedback
 */
@Data
@TableName("biz_user_feedback")
public class UserFeedback {

    @TableId
    @Schema(name = "id", description = "主键")
    private Long id;

    @Schema(name = "package_id", description = "归属分包")
    private String packageId;

    @Schema(name = "user_id", description = "用户id")
    private Long userId;

    @Schema(name = "content", description = "反馈内容")
    private String content;

    @Schema(name = "files", description = "附件")
    private String files;

    @Schema(name = "email", description = "邮箱")
    private String email;

    @Schema(name = "platform", description = "平台")
    private Integer platform;

    @Schema(name = "app_version", description = "版本号")
    private Long appVersion;

    @Schema(name = "os_version", description = "系统版本")
    private String osVersion;

    @Schema(name = "device_model", description = "设备型号")
    private String deviceModel;

    @Schema(name = "ip", description = "客户端IP")
    private String ip;

    @Schema(name = "app_lang", description = "客户端语言")
    private String appLang;

    @Schema(name = "country", description = "国家")
    private String country;

    @Schema(name = "create_time", description = "反馈时间(ms)")
    private Long createTime;
}
