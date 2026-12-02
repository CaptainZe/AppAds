package com.igg.admin.domain.bo.base;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 凭证管理编辑对象
 */
@Data
public class CertEditBo {

    @NotNull(message = "主键ID不能为空")
    @Schema(name = "id", description = "主键ID")
    private Long id;

    @NotNull(message = "凭证类型不能为空")
    @Schema(name = "cert_type", description = "凭证类型，1-OSS，2-推送(FCM/APNS)")
    private Integer certType;

    @NotBlank(message = "凭证 key 不能为空")
    @Schema(name = "cert_key", description = "凭证 key，唯一")
    private String certKey;

    @NotBlank(message = "凭证内容不能为空")
    @Schema(name = "cert_content", description = "凭证内容")
    private String certContent;
}
