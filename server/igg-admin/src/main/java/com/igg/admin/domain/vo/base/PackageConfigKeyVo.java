package com.igg.admin.domain.vo.base;

import com.igg.common.core.utils.AppUtils;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "package config key")
public class PackageConfigKeyVo {
    @Schema(name = "server_key", description = "server key")
    private String serverKey;

    public PackageConfigKeyVo() {
        this.serverKey = AppUtils.generateRandomAppSecret();
    }
}