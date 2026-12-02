package com.igg.api.domain.vo.sys;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "更新版本信息")
public class UpdateVersionVo {
    @Schema(description = "通知类型（应用在后台，在系统主界面弹窗）: 0: 跳转本体 1-跳转到指定地址（重定向地址）2-跳到gp详情", name = "remind_type")
    private Integer remindType;
    @Schema(description = "强制类型: 0: 不强制; 1: 强制; 2: 半强制", name = "force_update")
    private Integer forceUpdate;
    @Schema(description = "// 更新方式 1-优先应用商店（google play/appStore，即调商店app的更新弹框）  2-优先应用内（自定义弹框）", name = "update_method")
    private Integer updateMethod;
    @Schema(description = "下载地址 跳到商品app上指定的应用页", name = "download_url")
    private String downloadUrl;
    @Schema(description = "跳转地址 通过浏览器跳到指定地址", name = "redirect_url")
    private String redirectUrl;
    @Schema(description = "标题", name = "title")
    private String title;
    @Schema(description = "内容", name = "content")
    private String content;
    @Schema(description = "客户端版本", name = "client_version")
    private String clientVersion;
    @Schema(description = "内部版本号", name = "app_version")
    private Long appVersion;
}
