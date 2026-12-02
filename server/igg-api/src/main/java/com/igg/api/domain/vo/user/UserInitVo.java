package com.igg.api.domain.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户初始化 Response
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "用户初始化信息 ")
public class UserInitVo extends UserInfoVo {

    /**
     * 后续 API 请求 token
     */
    @Schema(description = "后续 API 请求 token", name = "token")
    private String token;

    /**
     * 是否强制走 DP：0否 1是（测试设备名单）
     */
    @Schema(description = "是否强制走 DP：0否 1是", name = "dp_force")
    private Integer dpForce;
}
