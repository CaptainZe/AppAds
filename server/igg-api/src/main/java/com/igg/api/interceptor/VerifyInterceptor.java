package com.igg.api.interceptor;

import cn.dev33.satoken.annotation.SaIgnore;
import cn.hutool.core.util.StrUtil;
import com.igg.api.service.sys.BizTokenService;
import com.igg.api.service.base.PackageConfigService;
import com.igg.common.core.utils.ip.IPUtils;
import com.igg.common.core.annotation.TokenPass;
import com.igg.common.core.domain.model.HeaderRequest;
import com.igg.common.core.exception.IGGException;
import com.igg.common.core.exception.IGGExceptionCode;
import com.igg.common.core.helper.LoginApiHelper;
import com.igg.common.core.utils.IDKeyUtil;
import com.igg.common.core.utils.JacksonUtils;
import com.igg.common.core.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 校验token拦截器
 *
 * @author Lcy
 * @since 3.3.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class VerifyInterceptor implements HandlerInterceptor {
    //流式对话会两次进入拦截器，所以加一个标记
    private final ApiSignature apiSignature;
    private final BizTokenService tokenService;
    private final PackageConfigService packageConfigService;

    @SneakyThrows
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 全局直接放过，不用校验
        if (handler instanceof HandlerMethod handlerMethod && handlerMethod.hasMethodAnnotation(SaIgnore.class)) {
            return true;
        }

        // header基础参数处理
        String base = request.getHeader(ApiSignature.BASE);
        HeaderRequest headerRequest;
        try {
            headerRequest = JacksonUtils.jsonToBean(base, HeaderRequest.class);

            LoginApiHelper.setHeaderRequest(headerRequest);
        } catch (Exception e) {
            log.error("headerRequest.base invalid. base: {}, msg: {}", base, e.getMessage());
            throw new IGGException(IGGExceptionCode.BASE_PARSE_ERROR);
        }

        String uri = request.getRequestURI();
        if (headerRequest == null) {
            log.error("客户端请求url:{} headerRequest.base invalid. base: {}", uri, base);
            throw new IGGException(IGGExceptionCode.BASE_PARSE_ERROR);
        } else if (StrUtil.isBlank(headerRequest.getDeviceId())) {
            log.error("客户端请求url:{} request without deviceId. base: {}", uri, base);
            throw new IGGException(IGGExceptionCode.BASE_PARSE_ERROR); // 需要上传设备ID
        } else if (StrUtil.isBlank(headerRequest.getPackageName())) {
            log.error("客户端请求url:{} request without packageName. base: {}", uri, base);
            throw new IGGException(IGGExceptionCode.BASE_PARSE_ERROR); // 需要上传包名
        } else if (StrUtil.isBlank(headerRequest.getAppLang())) {
            log.error("客户端请求url:{} request without appLang.", uri);
            throw new IGGException(IGGExceptionCode.BASE_PARSE_ERROR); // 需要上传APP语言
        }

        headerRequest.transferAppVersion();
        headerRequest.setIp(IPUtils.getIpAddr(request));

        String testUserId = request.getHeader("test_user_id");
        if (StrUtil.isNotBlank(testUserId)) { // 测试后门
            headerRequest.setDeviceId("000000"); // 赋值成 000000 回应包不会被加密
            headerRequest.setUserId(Long.valueOf(testUserId));
            fillAppId(headerRequest);
            log.info("[DEBUG] 客户端请求url:{} | api-userId:{} | base:{}",
                    uri, testUserId, base);
            return true;
        }

        // api签名验证（验签内也会 setAppId）；sign_pass 跳过验签时仍需解析 appId
        if (StrUtil.isBlank(request.getHeader("sign_pass"))) {
            apiSignature.verify(request, base, headerRequest);
        } else {
            fillAppId(headerRequest);
        }

        // 放过token验证
        if (handler instanceof HandlerMethod handlerMethod && handlerMethod.hasMethodAnnotation(TokenPass.class)) {
            return true;
        }

        // 到这里就是要鉴权的
        String token = request.getHeader(ApiSignature.TOKEN);
        if (StrUtil.isNotBlank(token)) {
            // 返回登录用户ID
            Long userId = verifyToken(token, headerRequest.getDeviceId(), headerRequest.getPackageName(), uri);
            headerRequest.setUserId(userId);
            return true;
        }

        log.error("客户端请求url:{} | deviceId: {} | token is empty!!!", uri, headerRequest.getDeviceId());
        throw new IGGException(IGGExceptionCode.TOKEN_VERIFY_ERROR);
    }

    /**
     * 请求结束，清理登录用户信息
     * 和请求数据的标记
     * 这个方法不管是否发生异常都会走保证一定能清理掉
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 清理标记
        LoginApiHelper.clear();
    }

    /** 按 packageName 解析并写入 appId（设备映射 / 建号依赖） */
    private void fillAppId(HeaderRequest headerRequest) {
        Integer appId = packageConfigService.getAppId(headerRequest.getPackageName());
        if (appId == null) {
            log.info("找不到匹配的 appId: packageName:{}", headerRequest.getPackageName());
            throw new IGGException(IGGExceptionCode.PACKAGE_NAME_ERROR);
        }
        headerRequest.setAppId(appId);
    }

    /**
     * 验证token是否有效
     */
    @SneakyThrows
    private Long verifyToken(String token, String deviceId, String packageName, String uri) {
        Claims claims = JwtUtils.verifyJwt(token);
        if (claims == null) {
            log.error("客户端请求url:{} JwtUtils.verifyJwt fail. deviceId: {} | token: {}", uri, deviceId, token);
            throw new IGGException(IGGExceptionCode.TOKEN_VERIFY_ERROR);
        }

        Long userId = IDKeyUtil.toLong(claims.getSubject());
        if (userId == null) {
            log.error("客户端请求url:{} verifyToken userId is null, token:{}, deviceId:{}, claims.Subject: {}",
                    uri, token, deviceId, claims.getSubject());
            throw new IGGException(IGGExceptionCode.TOKEN_VERIFY_ERROR);
        }

        // 验证 TOKEN
        String loginToken = tokenService.getToken(userId, deviceId, packageName);
        if (StrUtil.isBlank(loginToken)) { // TOKEN 过期了
            log.error("客户端请求url:{} TOKEN 过期了, userId:{} | deviceId: {} | requestToken: {}",
                    uri, userId, deviceId, token);
            throw new IGGException(IGGExceptionCode.TOKEN_TIMEOUT);
        } else if (!token.equals(loginToken)) { // TOKEN 不一致
            log.error("客户端请求url:{} token not match | userId:{} | deviceId: {} | requestToken: {} | svrToken: {}",
                    uri, userId, deviceId, token, loginToken);
            throw new IGGException(IGGExceptionCode.TOKEN_VERIFY_ERROR);
        } else {
            tokenService.setToken(userId, deviceId, packageName, loginToken); // 请求成功重新刷新过期时间
            return userId;
        }
    }
}