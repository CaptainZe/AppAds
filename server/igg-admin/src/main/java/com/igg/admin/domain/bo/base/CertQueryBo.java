package com.igg.admin.domain.bo.base;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * 凭证管理查询对象
 */
@Data
public class CertQueryBo {

    @Schema(name = "cert_type", description = "凭证类型，1-OSS，2-推送(FCM/APNS)")
    private Integer certType;

    @Schema(name = "cert_key", description = "凭证 key")
    private String certKey;

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Map<String, Object> params = new HashMap<>();
}
