package com.igg.api.domain.bo.file;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 上传成功回调
 */
@Data
@Schema(description = "上传成功回调")
public class UploadSuccessBo {

    @NotEmpty(message = "content required")
    @Schema(description = "成功文件列表", name = "content")
    private List<UploadSuccessItemBo> content;
}
