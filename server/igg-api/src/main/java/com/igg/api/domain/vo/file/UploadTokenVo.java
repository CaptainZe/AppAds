package com.igg.api.domain.vo.file;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 上传 token 响应
 */
@Data
@Schema(description = "上传 token 响应")
public class UploadTokenVo {

    @Schema(description = "GCS bucket", name = "bucket")
    private String bucket;

    @Schema(description = "是否已上传：0-否 1-是", name = "exist")
    private Integer exist;

    @Schema(description = "服务器时间(秒)", name = "server_time")
    private Integer serverTime;

    @Schema(description = "对象相对路径", name = "path")
    private String path;

    @Schema(description = "token 过期时间(ms)", name = "expire")
    private Long expire;

    @Schema(description = "文件域名", name = "domain")
    private String domain;

    @Schema(description = "GCS OAuth token", name = "token")
    private String token;
}
