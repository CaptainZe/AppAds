package com.igg.admin.domain.vo.push;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 推送文案视图
 */
@Data
public class NoticeContentVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "归属包")
    private String packageId;

    @Schema(description = "类型")
    private Integer type;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "内容")
    private String body;

    @Schema(description = "图片URL")
    private String image;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "更新时间")
    private Long updateTime;

    @Schema(description = "创建时间")
    private Long createTime;
}
