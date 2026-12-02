package com.igg.admin.domain.bo.bizconfig;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class DomainBlacklistQueryBo {

    @Schema(description = "域名")
    private String domain;

    @Schema(description = "名称")
    private String name;
}
