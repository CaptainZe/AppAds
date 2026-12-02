package com.igg.admin.domain.bo.push;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 推送视频查询
 */
@Data
public class NoticeVideoQueryBo {

    @Schema(description = "归属包")
    private String packageId;

    @Schema(description = "类型：1热门/2擦边/3召回")
    private Integer type;

    @Schema(description = "状态：1启用 0停用")
    private Integer status;
}
