package com.igg.mybatis.domain.push;

import com.baomidou.mybatisplus.annotation.TableName;
import com.igg.mybatis.core.domain.BizEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 推送内容配置 biz_notice_content
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_notice_content")
public class NoticeContent extends BizEntity {

    @Schema(description = "归属包")
    private String packageId;

    @Schema(description = "类型：1热门视频/2擦边视频/3召回推送（对齐 PushDataType）")
    private Integer type;

    @Schema(description = "标题（多语言JSON）")
    private String title;

    @Schema(description = "内容（多语言JSON）")
    private String body;

    @Schema(description = "图片URL")
    private String image;

    @Schema(description = "状态：1启用 0停用")
    private Integer status;
}
