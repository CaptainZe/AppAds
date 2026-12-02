package com.igg.mybatis.domain.push;

import com.baomidou.mybatisplus.annotation.TableName;
import com.igg.mybatis.core.domain.BizEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 推送视频池 biz_notice_video（对标 vd_push_video_pool，无 language / 无统计）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_notice_video")
public class NoticeVideo extends BizEntity {

    @Schema(description = "类型：1热门/2擦边/3召回（对齐 PushDataType）")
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

    @Schema(description = "状态：1启用 0停用")
    private Integer status;
}
