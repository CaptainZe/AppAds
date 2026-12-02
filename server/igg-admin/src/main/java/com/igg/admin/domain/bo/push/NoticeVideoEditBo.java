package com.igg.admin.domain.bo.push;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 推送视频修改
 */
@Data
public class NoticeVideoEditBo {

    @NotNull(message = "主键不能为空")
    @Schema(description = "主键ID")
    private Long id;

    @NotNull(message = "类型不能为空")
    @Schema(description = "类型：1热门/2擦边/3召回")
    private Integer type;

    @NotBlank(message = "归属包不能为空")
    @Schema(description = "归属包")
    private String packageId;

    @Schema(description = "视频封面")
    private String imageUrl;

    @Schema(description = "视频封面原图")
    private String orgImageUrl;

    @NotBlank(message = "视频地址不能为空")
    @Schema(description = "视频地址")
    private String url;

    @Schema(description = "排序号")
    private Integer orderNum;

    @NotNull(message = "状态不能为空")
    @Schema(description = "状态：1启用 0停用")
    private Integer status;
}
