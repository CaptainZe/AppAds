package com.igg.api.domain.bo.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 第三方登录（仅 accountId，不做 SDK 验票）
 */
@Data
@Schema(description = "第三方登录")
public class ThirdLoginBo {

    @NotNull(message = "type required")
    @Schema(description = "账号类型 AccountTypeEnum", name = "type")
    private Integer type;

    @NotBlank(message = "accountId required")
    @Schema(description = "第三方账号id", name = "account_id")
    private String accountId;
}
