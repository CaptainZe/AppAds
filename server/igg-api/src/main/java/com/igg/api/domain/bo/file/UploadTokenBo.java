package com.igg.api.domain.bo.file;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 申请上传 token
 */
@Data
@Schema(description = "申请上传 token")
public class UploadTokenBo {

    @NotNull(message = "applyToken required")
    @Schema(description = "是否申请 token：0-否 1-是", name = "apply_token")
    private Integer applyToken;

    @NotBlank(message = "fileKey required")
    @Schema(description = "文件唯一 hash", name = "file_key")
    private String fileKey;

    @NotBlank(message = "name required")
    @Schema(description = "原始文件名（取后缀）", name = "name")
    private String name;

    @NotNull(message = "fileType required")
    @Schema(description = "文件类型 FileTypeEnum", name = "file_type")
    private Integer fileType;
}
