package com.igg.admin.domain.vo.push;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 推送视频视图
 */
@Data
public class NoticeVideoVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "类型")
    private Integer type;

    @Schema(description = "归属包")
    private String packageId;

    @Schema(description = "视频封面")
    private String imageUrl;

    @Schema(description = "视频封面原图")
    private String orgImageUrl;

    @Schema(description = "视频地址")
    private String url;

    @Schema(description = "排序号")
    private Integer orderNum;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "更新时间")
    private Long updateTime;

    @Schema(description = "创建时间")
    private Long createTime;
}
