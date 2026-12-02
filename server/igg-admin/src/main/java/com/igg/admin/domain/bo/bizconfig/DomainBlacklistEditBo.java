package com.igg.admin.domain.bo.bizconfig;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DomainBlacklistEditBo {

    @NotNull(message = "主键不能为空")
    @Schema(description = "主键")
    private Long id;

    @NotBlank(message = "域名不能为空")
    @Schema(description = "域名")
    private String domain;

    @Schema(description = "域名名称")
    private String name;
}
