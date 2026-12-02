package com.igg.admin.web.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.igg.admin.domain.vo.LoginVo;
import com.igg.admin.web.service.SysLoginService;
import com.igg.admin.web.service.impl.PasswordAuthStrategy;
import com.igg.common.core.domain.R;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证
 */
@SaIgnore
@RequiredArgsConstructor
@RestController
@RequestMapping("/auth")
@Tag(name = "v1_auth")
public class AuthController {

    private final PasswordAuthStrategy passwordAuthStrategy;
    private final SysLoginService loginService;

    @PostMapping("/login")
    public R<LoginVo> login(@RequestBody String body) {
        return R.ok(passwordAuthStrategy.login(body));
    }

    @PostMapping("/logout")
    public R<Void> logout() {
        loginService.logout();
        return R.ok("退出成功");
    }
}
