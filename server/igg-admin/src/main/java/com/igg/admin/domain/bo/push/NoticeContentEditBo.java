package com.igg.admin.domain.bo.push;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 推送文案编辑
 */
@Data
public class NoticeContentEditBo {

    @NotNull(message = "主键不能为空")
    @Schema(description = "主键ID")
    private Long id;

    @NotBlank(message = "归属包不能为空")
    @Schema(description = "归属包")
    private String packageId;

    @Schema(description = "类型：1热门视频/2擦边视频/3召回推送")
    private Integer type;

    @NotBlank(message = "标题不能为空")
    @Schema(description = "标题（多语言JSON）")
    private String title;

    @NotBlank(message = "内容不能为空")
    @Schema(description = "内容（多语言JSON）")
    private String body;

    @Schema(description = "图片URL")
    private String image;

    @NotNull(message = "状态不能为空")
    @Schema(description = "状态：1启用 0停用")
    private Integer status;
}
