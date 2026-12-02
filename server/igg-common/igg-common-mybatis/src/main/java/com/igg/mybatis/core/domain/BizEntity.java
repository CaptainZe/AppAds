package com.igg.mybatis.core.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Entity基类
 *
 */

@Data
public class BizEntity {
    @TableId
    @Schema(name = "id", description = "id")
    private Long id;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(name = "update_time", description = "修改时间")
    private Long updateTime;

    @TableField(fill = FieldFill.INSERT)
    @Schema(name = "create_time", description = "创建时间")
    private Long createTime;

}
