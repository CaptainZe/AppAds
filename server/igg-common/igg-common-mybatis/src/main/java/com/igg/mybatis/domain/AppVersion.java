package com.igg.mybatis.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * App版本管理 biz_app_version（表无 update_time）
 */
@Data
@TableName("biz_app_version")
public class AppVersion {

    @TableId
    @Schema(name = "id", description = "主键ID")
    private Long id;

    @Schema(name = "os", description = "1-安卓 2-IOS 3-PC 4-MAC")
    private Integer os;

    @Schema(name = "version_id", description = "内部版本号")
    private Long versionId;

    @Schema(name = "client_version", description = "外部版本号")
    private String clientVersion;

    @Schema(name = "package_name", description = "壳包名称")
    private String packageName;

    @Schema(name = "title", description = "弹窗标题多语言json")
    private String title;

    @Schema(name = "contents", description = "弹窗简介多语言json")
    private String contents;

    @Schema(name = "begin_version", description = "生效起始版本")
    private Long beginVersion;

    @Schema(name = "end_version", description = "生效截止版本")
    private Long endVersion;

    @Schema(name = "publish_time", description = "生效时间")
    private Long publishTime;

    @Schema(name = "force_update", description = "强制类型: 0不强制; 1强制; 2半强制")
    private Integer forceUpdate;

    @Schema(name = "remind_type", description = "通知类型: 0跳转本体 1重定向")
    private Integer remindType;

    @Schema(name = "update_method", description = "更新方式 1优先商店 2优先应用内")
    private Integer updateMethod;

    @Schema(name = "status", description = "1-上架 2-待上架")
    private Integer status;

    @Schema(name = "download_url", description = "下载地址")
    private String downloadUrl;

    @Schema(name = "redirect_url", description = "重定向地址")
    private String redirectUrl;

    @TableField(fill = FieldFill.INSERT)
    @Schema(name = "create_time", description = "创建时间")
    private Long createTime;
}
