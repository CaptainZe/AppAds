package com.igg.api.domain.bo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 用户反馈
 */
@Data
@Schema(description = "用户反馈")
public class UserFeedbackBo {

    @NotBlank(message = "content required")
    @Schema(description = "反馈内容", name = "content")
    private String content;

    @Schema(description = "附件（逗号或JSON）", name = "files")
    private String files;

    @Schema(description = "邮箱", name = "email")
    private String email;
}
