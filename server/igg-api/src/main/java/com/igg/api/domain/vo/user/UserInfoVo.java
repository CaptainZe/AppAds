package com.igg.api.domain.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户信息 Response
 */
@Data
@Schema(description = "用户信息")
public class UserInfoVo {
    /**
     * 用户信息
     */
    @Schema(description = "用户信息", name = "user_info")
    private UserVo userInfo;
}
