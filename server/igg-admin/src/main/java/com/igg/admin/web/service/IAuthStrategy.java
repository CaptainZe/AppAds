package com.igg.admin.web.service;

import com.igg.admin.domain.vo.LoginVo;
import com.igg.common.core.exception.ServiceException;
import com.igg.common.core.utils.SpringUtils;

/**
 * 授权策略
 */
public interface IAuthStrategy {

    String BASE_NAME = "AuthStrategy";

    /**
     * 按授权类型登录（多策略扩展用；当前仅 password）
     */
    static LoginVo login(String body, String grantType) {
        String beanName = grantType + BASE_NAME;
        if (!SpringUtils.containsBean(beanName)) {
            throw new ServiceException("授权类型不正确!");
        }
        IAuthStrategy instance = SpringUtils.getBean(beanName);
        return instance.login(body);
    }

    LoginVo login(String body);
}
