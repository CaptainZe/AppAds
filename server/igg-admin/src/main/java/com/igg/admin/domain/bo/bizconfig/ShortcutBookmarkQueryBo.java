package com.igg.admin.domain.bo.bizconfig;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class ShortcutBookmarkQueryBo {

    @Schema(description = "归属包")
    private String packageId;

    @Schema(description = "书签名称")
    private String name;

    @Schema(description = "状态")
    private Integer status;
}
