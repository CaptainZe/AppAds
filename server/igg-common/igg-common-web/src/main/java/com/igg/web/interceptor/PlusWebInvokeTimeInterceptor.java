package com.igg.web.interceptor;

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import com.igg.common.core.utils.JsonUtils;
import com.igg.web.filter.RepeatedlyRequestWrapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.BufferedReader;
import java.util.Map;

/**
 * web的调用时间统计拦截器
 * dev环境有效
 *
 * @since 3.3.0
 */
@Slf4j
public class PlusWebInvokeTimeInterceptor implements HandlerInterceptor {
    private static final String TIMING_STARTED = "TIMING_STARTED";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
//        if(EnvUtils.isProd()){
//            return true;
//        }
        // 检查计时是否已经开始
        if (request.getAttribute(TIMING_STARTED) != null) {
            return true;
        }
        String url = request.getMethod() + " " + request.getRequestURI();

        // 打印请求参数（原有逻辑）
        if (isJsonRequest(request)) {
            String jsonParam = "";
            if (request instanceof RepeatedlyRequestWrapper) {
                BufferedReader reader = request.getReader();
                jsonParam = IoUtil.read(reader);
            }
            log.info("开始请求 => URL[{}],参数类型[json],参数:[{}],base:[{}],token:[{}]",
                    url, jsonParam,request.getHeader("base"),request.getHeader("token"));
        } else {
            Map<String, String[]> parameterMap = request.getParameterMap();
            if (MapUtil.isNotEmpty(parameterMap)) {
                String parameters = JsonUtils.toJsonString(parameterMap);
                log.info("开始请求 => URL[{}],参数类型[param],参数:[{}],base:[{}],token:[{}]", url, parameters,request.getHeader("base"),request.getHeader("token"));
            } else {
                log.info("开始请求 => URL[{}],无参数,base:[{}],token:[{}]", url,request.getHeader("base"),request.getHeader("token"));
            }
        }
        // 标记计时已开始
        request.setAttribute(TIMING_STARTED, System.currentTimeMillis());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
//        if(EnvUtils.isProd()){
//            return;
//        }
        // 只有开始过计时的请求才执行完成逻辑
        Long startTime = (Long)request.getAttribute(TIMING_STARTED);
        if (startTime == null) {
            return;
        }
        // 清理标记
        request.removeAttribute(TIMING_STARTED);
        String url = request.getMethod() + " " + request.getRequestURI();
        log.info("结束请求 => URL[{}],耗时:[{}]毫秒", url, System.currentTimeMillis() - startTime);

    }
    /**
     * 判断本次请求的数据类型是否为json
     *
     * @param request request
     * @return boolean
     */
    private boolean isJsonRequest(HttpServletRequest request) {
        String contentType = request.getContentType();
        if (contentType != null) {
            return StrUtil.startWithIgnoreCase(contentType, MediaType.APPLICATION_JSON_VALUE);
        }
        return false;
    }

}
