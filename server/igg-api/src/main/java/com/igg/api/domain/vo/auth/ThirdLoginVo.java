package com.igg.api.domain.vo.auth;

import com.igg.api.domain.vo.user.UserVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 第三方登录结果
 */
@Data
@Schema(description = "第三方登录结果")
public class ThirdLoginVo {

    @Schema(description = "用户信息", name = "user_info")
    private UserVo userInfo;

    @Schema(description = "登录token", name = "token")
    private String token;
}
