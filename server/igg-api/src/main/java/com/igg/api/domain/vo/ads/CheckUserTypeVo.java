package com.igg.api.domain.vo.ads;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 广告用户判定结果
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "广告用户判定结果")
public class CheckUserTypeVo {

    @Schema(description = "用户类型：0自然 1广告", name = "user_type")
    private Integer userType;
}
