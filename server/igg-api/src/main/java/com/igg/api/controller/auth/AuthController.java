package com.igg.api.controller.auth;

import com.igg.api.domain.bo.auth.FcmTokenBo;
import com.igg.api.domain.bo.auth.ThirdLoginBo;
import com.igg.api.domain.vo.ResultVo;
import com.igg.api.domain.vo.auth.ThirdLoginVo;
import com.igg.api.manager.auth.AuthManager;
import com.igg.common.core.domain.R;
import com.igg.common.core.helper.LoginApiHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 鉴权 / 登录
 */
@Tag(name = "鉴权登录")
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthManager authManager;

    @Operation(summary = "更新 FCM Token")
    @PostMapping("/fcmToken")
    public R<ResultVo<Boolean>> fcmToken(@Validated @RequestBody FcmTokenBo bo) {
        authManager.fcmToken(LoginApiHelper.getUserId(), bo.getToken());
        return R.data(ResultVo.data(true));
    }

    @Operation(summary = "第三方登录（仅 accountId）")
    @PostMapping("/thirdLogin")
    public R<ThirdLoginVo> thirdLogin(@Validated @RequestBody ThirdLoginBo bo) {
        return R.data(authManager.thirdLogin(bo));
    }

    @Operation(summary = "账号注销")
    @PostMapping("/logout")
    public R<ResultVo<Boolean>> logout() {
        authManager.logout();
        return R.data(ResultVo.data(true));
    }
}
