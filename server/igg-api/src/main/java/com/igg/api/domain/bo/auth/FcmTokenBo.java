package com.igg.api.domain.bo.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "FCM Token")
public class FcmTokenBo {

    @NotBlank(message = "token required")
    @Schema(description = "FCM token", name = "token")
    private String token;
}
