package com.igg.mybatis.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 递增id记录器 biz_alloc_id
 */
@Data
@TableName("biz_alloc_id")
public class AllocId {

    @TableId(value = "id")
    @Schema(name = "id", description = "主键ID")
    private Long id;

    @Schema(name = "type", description = "数据类型")
    private Integer type;

    @Schema(name = "sequence", description = "最新id值")
    private Long sequence;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(name = "update_time", description = "更新时间")
    private Long updateTime;

    @TableField(fill = FieldFill.INSERT)
    @Schema(name = "create_time", description = "创建时间")
    private Long createTime;
}
