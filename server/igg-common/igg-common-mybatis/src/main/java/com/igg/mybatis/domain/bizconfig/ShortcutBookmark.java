package com.igg.mybatis.domain.bizconfig;

import com.baomidou.mybatisplus.annotation.TableName;
import com.igg.mybatis.core.domain.BizEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统快捷书签 biz_shortcut_bookmark（对标 vd_shortcut_bookmark，无 country）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_shortcut_bookmark")
public class ShortcutBookmark extends BizEntity {

    @Schema(description = "归属包")
    private String packageId;

    @Schema(description = "书签名称")
    private String name;

    @Schema(description = "书签 icon")
    private String iconUrl;

    @Schema(description = "书签地址")
    private String url;

    @Schema(description = "书签描述")
    private String description;

    @Schema(description = "排序号")
    private Integer orderNum;

    @Schema(description = "状态：1启用 0停用")
    private Integer status;
}
