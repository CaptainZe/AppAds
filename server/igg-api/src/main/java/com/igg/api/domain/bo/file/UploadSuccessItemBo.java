package com.igg.api.domain.bo.file;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 上传成功单项
 */
@Data
@Schema(description = "上传成功单项")
public class UploadSuccessItemBo {

    @Schema(description = "文件唯一 hash", name = "file_key")
    private String fileKey;

    @Schema(description = "文件路径（相对或绝对）", name = "path")
    private String path;
}
