package com.igg.admin.domain.bo.base;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * App 版本查询
 */
@Data
public class AppVersionQueryBo {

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

    @Schema(name = "force_update", description = "升级方式")
    private Integer forceUpdate;

    @Schema(name = "remind_type", description = "通知类型")
    private Integer remindType;

    @Schema(name = "update_method", description = "更新方式")
    private Integer updateMethod;

    @Schema(name = "status", description = "状态")
    private Integer status;

    @Schema(name = "download_url", description = "下载地址")
    private String downloadUrl;

    @Schema(name = "redirect_url", description = "重定向地址")
    private String redirectUrl;

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Map<String, Object> params = new HashMap<>();
}
