package com.igg.admin.domain.bo.bizconfig;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ShortcutBookmarkEditBo {

    @NotNull(message = "主键不能为空")
    @Schema(description = "主键")
    private Long id;

    @NotBlank(message = "归属包不能为空")
    @Schema(description = "归属包")
    private String packageId;

    @NotBlank(message = "书签名称不能为空")
    @Schema(description = "书签名称")
    private String name;

    @Schema(description = "书签 icon")
    private String iconUrl;

    @NotBlank(message = "书签地址不能为空")
    @Schema(description = "书签地址")
    private String url;

    @Schema(description = "书签描述")
    private String description;

    @Schema(description = "排序号")
    private Integer orderNum;

    @NotNull(message = "状态不能为空")
    @Schema(description = "状态：1启用 0停用")
    private Integer status;
}
