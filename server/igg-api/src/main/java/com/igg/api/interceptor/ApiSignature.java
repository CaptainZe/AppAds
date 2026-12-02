package com.igg.api.interceptor;

import cn.hutool.core.util.ObjUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.igg.mybatis.domain.PackageConfig;
import com.igg.api.service.base.PackageConfigService;
import com.igg.common.core.domain.model.HeaderRequest;
import com.igg.common.core.exception.IGGException;
import com.igg.common.core.exception.IGGExceptionCode;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * api签名验证
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ApiSignature {

    protected final static String BASE = "base";
    protected final static String TIMESTAMP = "timestamp";
    protected final static String NONCE = "nonce";
    protected final static String SIGN = "sign";
    protected final static String TOKEN = "token";

    private final PackageConfigService packageConfigService;

    /**
     * 请求验证
     */
    @SneakyThrows
    public void verify(HttpServletRequest request, String base,
                       HeaderRequest headerRequest) {
        String timestamp = request.getHeader(TIMESTAMP);
        String nonce = request.getHeader(NONCE);
        String sign = request.getHeader(SIGN);

        if (StringUtils.isBlank(headerRequest.getDeviceId()) || headerRequest.getOs() == 0) {
            throw new IGGException(IGGExceptionCode.BASE_ERROR);
        }

        if (StringUtils.isBlank(timestamp) ||
                StringUtils.isBlank(nonce) ||
                StringUtils.isBlank(sign) ||
                StringUtils.isBlank(base)) {
            throw new IGGException(IGGExceptionCode.VERIFY_ERROR);
        }

        PackageConfig packageConfig = packageConfigService.getPackageConfig(headerRequest.getPackageName());
        if (ObjUtil.isNull(packageConfig) || StringUtils.isBlank(packageConfig.getServerKey())) {
            log.error("客户端请求url:{}, base:{}, 找不到匹配的服务端包名: packageName:{}",
                    request.getRequestURI(), base, headerRequest.getPackageName());
            throw new IGGException(IGGExceptionCode.PACKAGE_NAME_ERROR);
        }

        Integer appId = null;
        try {
            appId = Integer.parseInt(packageConfig.getPackageId());
        } catch (NumberFormatException e) {
            log.info("找不到匹配的 appId: packageName:{}", headerRequest.getPackageName());
            throw new IGGException(IGGExceptionCode.PACKAGE_NAME_ERROR);
        }
        headerRequest.setAppId(appId);

        // 签名串
        String signStr = String.format("base=%s&nonce=%s&timestamp=%s%s", base, nonce, timestamp, packageConfig.getServerKey());
        String signature = DigestUtil.md5Hex(signStr).toUpperCase();

        // 打印日志
        if (!signature.equals(sign)) {
            log.error("客户端请求url:{}, base:{}, 服务端签名不匹配 signStr:{} | serverSign:{} | sign:{}",
                    request.getRequestURI(), base, signStr, signature, sign);
            throw new IGGException(IGGExceptionCode.VERIFY_ERROR);
        }
    }
}