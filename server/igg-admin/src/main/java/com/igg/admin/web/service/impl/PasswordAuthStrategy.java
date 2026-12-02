package com.igg.admin.web.service.impl;

import cn.dev33.satoken.stp.SaLoginModel;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.igg.admin.domain.vo.LoginVo;
import com.igg.admin.system.domain.SysUser;
import com.igg.admin.system.domain.vo.SysUserVo;
import com.igg.admin.system.mapper.SysUserMapper;
import com.igg.admin.web.service.IAuthStrategy;
import com.igg.admin.web.service.SysLoginService;
import com.igg.common.core.constant.Constants;
import com.igg.common.core.constant.GlobalConstants;
import com.igg.common.core.domain.model.LoginUser;
import com.igg.common.core.domain.model.PasswordLoginBody;
import com.igg.common.core.enums.LoginType;
import com.igg.common.core.enums.UserStatus;
import com.igg.common.core.enums.UserType;
import com.igg.common.core.exception.user.CaptchaException;
import com.igg.common.core.exception.user.CaptchaExpireException;
import com.igg.common.core.exception.user.UserException;
import com.igg.common.core.utils.JsonUtils;
import com.igg.common.core.utils.MessageUtils;
import com.igg.common.core.utils.ValidatorUtils;
import com.igg.redis.utils.RedisUtils;
import com.igg.satoken.utils.LoginHelper;
import com.igg.web.config.properties.CaptchaProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 密码认证策略
 */
@Slf4j
@Service("password" + IAuthStrategy.BASE_NAME)
@RequiredArgsConstructor
public class PasswordAuthStrategy implements IAuthStrategy {

    private final CaptchaProperties captchaProperties;
    private final SysLoginService loginService;
    private final SysUserMapper userMapper;

    @Override
    public LoginVo login(String body) {
        PasswordLoginBody loginBody = JsonUtils.parseObject(body, PasswordLoginBody.class);
        ValidatorUtils.validate(loginBody);
        String username = loginBody.getUsername();
        String password = loginBody.getPassword();
        String code = loginBody.getCode();
        String uuid = loginBody.getUuid();

        if (captchaProperties.getEnable()) {
            validateCaptcha(username, code, uuid);
        }

        SysUserVo user = loadUserByUsername(username);
        if (!UserType.SYS_USER.getUserType().equals(user.getUserType())) {
            throw new UserException("user.type.error");
        }
        loginService.checkLogin(LoginType.PASSWORD, username, () -> !BCrypt.checkpw(password, user.getPassword()));
        LoginUser loginUser = loginService.buildLoginUser(user);

        SaLoginModel model = new SaLoginModel();
        model.setTimeout(86400L);
        model.setActiveTimeout(86400L);
        LoginHelper.login(loginUser, model);

        LoginVo loginVo = new LoginVo();
        loginVo.setAccessToken(StpUtil.getTokenValue());
        loginVo.setExpireIn(StpUtil.getTokenTimeout());
        return loginVo;
    }

    private void validateCaptcha(String username, String code, String uuid) {
        String verifyKey = GlobalConstants.CAPTCHA_CODE_KEY + Objects.toString(uuid, "");
        String captcha = RedisUtils.getCacheObject(verifyKey);
        RedisUtils.deleteObject(verifyKey);
        if (captcha == null) {
            loginService.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.jcaptcha.expire"));
            throw new CaptchaExpireException();
        }
        if (!code.equalsIgnoreCase(captcha)) {
            loginService.recordLogininfor(username, Constants.LOGIN_FAIL, MessageUtils.message("user.jcaptcha.error"));
            throw new CaptchaException();
        }
    }

    private SysUserVo loadUserByUsername(String username) {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .select(SysUser::getUserName, SysUser::getStatus)
                .eq(SysUser::getUserName, username));
        if (ObjectUtil.isNull(user)) {
            log.info("登录用户：{} 不存在.", username);
            throw new UserException("user.not.exists", username);
        }
        if (UserStatus.DISABLE.getCode().equals(user.getStatus())) {
            log.info("登录用户：{} 已被停用.", username);
            throw new UserException("user.blocked", username);
        }
        return userMapper.selectUserByUserName(username);
    }
}
