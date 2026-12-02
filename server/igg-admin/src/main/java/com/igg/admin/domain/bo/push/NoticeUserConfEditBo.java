package com.igg.admin.domain.bo.push;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 推送用户队列配置编辑
 */
@Data
public class NoticeUserConfEditBo {

    @NotNull(message = "主键不能为空")
    @Schema(description = "主键ID")
    private Long id;

    @NotBlank(message = "归属包不能为空")
    @Schema(description = "归属包（一包一条）")
    private String packageId;

    @Schema(description = "最小版本号，0不限")
    private Long minVersion;

    @Schema(description = "最大活跃天数，0不限")
    private Integer activeDays;

    @NotNull(message = "状态不能为空")
    @Schema(description = "状态：1启用 0停用")
    private Integer status;
}
