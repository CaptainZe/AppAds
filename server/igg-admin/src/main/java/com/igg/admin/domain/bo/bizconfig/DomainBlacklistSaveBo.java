package com.igg.admin.domain.bo.bizconfig;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DomainBlacklistSaveBo {

    @NotBlank(message = "域名不能为空")
    @Schema(description = "域名")
    private String domain;

    @Schema(description = "域名名称")
    private String name;
}
