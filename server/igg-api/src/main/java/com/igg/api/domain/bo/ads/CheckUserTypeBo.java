package com.igg.api.domain.bo.ads;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 广告用户判定入参（AF campaign / afStatus）
 */
@Data
@Schema(description = "广告用户判定")
public class CheckUserTypeBo {

    @Schema(description = "AppsFlyer campaign", name = "campaign")
    private String campaign;

    @Schema(description = "AppsFlyer af_status", name = "af_status")
    private String afStatus;
}
