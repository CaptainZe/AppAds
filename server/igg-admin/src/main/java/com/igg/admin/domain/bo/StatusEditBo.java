package com.igg.admin.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 批量修改状态
 */
@Data
@Schema(description = "修改状态业务对象")
public class StatusEditBo {

    @Size(min = 1, message = "请选择要修改的行")
    @NotNull(message = "主键不能为空")
    @Schema(name = "ids", description = "id数组")
    private List<Long> ids;

    @NotNull(message = "状态不能为空")
    @Schema(name = "status", description = "1-上架 2-下架")
    private Integer status;
}
