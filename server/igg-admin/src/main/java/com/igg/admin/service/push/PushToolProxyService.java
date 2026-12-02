package com.igg.admin.service.push;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import com.igg.common.core.domain.R;
import com.igg.common.core.exception.base.BaseException;
import com.igg.common.core.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 转发推送工具请求到 igg-api（不在 admin 重做 PushService）。
 * <p>igg-api 使用 Jackson SNAKE_CASE，转发 body 必须用 snake_case 字段名。
 */
@Slf4j
@Service
public class PushToolProxyService {

    @Value("${api-proxy.base-url:http://127.0.0.1:8180}")
    private String apiBaseUrl;

    @Value("${api-proxy.timeout-ms:120000}")
    private int timeoutMs;

    public R<Map<String, Object>> refreshUserCache(String packageId) {
        Map<String, Object> body = new HashMap<>(2);
        body.put("package_id", packageId);
        return post("/api/push/tool/refreshUserCache", body);
    }

    public R<Map<String, Object>> testPush(Long userId, Integer pushDataType, Integer noticeType) {
        Map<String, Object> body = new HashMap<>(8);
        body.put("user_id", userId);
        body.put("push_data_type", pushDataType);
        if (noticeType != null) {
            body.put("notice_type", noticeType);
        }
        return post("/api/push/tool/testPush", body);
    }

    public R<Map<String, Object>> queueLen() {
        String url = trimSlash(apiBaseUrl) + "/api/push/tool/queueLen";
        try {
            HttpResponse resp = HttpRequest.get(url).timeout(timeoutMs).execute();
            return parseR(resp);
        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            log.error("[push-tool-proxy] queueLen failed url={}", url, e);
            throw new BaseException("调用 api 失败: " + e.getMessage());
        }
    }

    private R<Map<String, Object>> post(String path, Object body) {
        String url = trimSlash(apiBaseUrl) + path;
        try {
            HttpResponse resp = HttpRequest.post(url)
                .header("Content-Type", "application/json")
                .body(JsonUtils.toJsonString(body))
                .timeout(timeoutMs)
                .execute();
            return parseR(resp);
        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            log.error("[push-tool-proxy] post failed url={}", url, e);
            throw new BaseException("调用 api 失败: " + e.getMessage());
        }
    }

    private R<Map<String, Object>> parseR(HttpResponse resp) {
        if (resp == null) {
            throw new BaseException("api 无响应");
        }
        String body = resp.body();
        if (StrUtil.isBlank(body)) {
            throw new BaseException("api 响应为空, httpStatus=" + resp.getStatus());
        }
        R<Map<String, Object>> r = JsonUtils.parseObject(body, new TypeReference<R<Map<String, Object>>>() {
        });
        if (r == null) {
            throw new BaseException("api 响应解析失败: " + body);
        }
        if (r.getCode() != R.SUCCESS) {
            throw new BaseException(StrUtil.blankToDefault(r.getMsg(), "api 业务失败"));
        }
        // api 响应为 snake_case，转成 camelCase 供 admin-ui 使用
        if (r.getData() != null) {
            r.setData(toCamelKeyMap(r.getData()));
        }
        return r;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> toCamelKeyMap(Map<String, Object> src) {
        Map<String, Object> out = new LinkedHashMap<>(src.size());
        for (Map.Entry<String, Object> e : src.entrySet()) {
            String key = snakeToCamel(e.getKey());
            Object val = e.getValue();
            if (val instanceof Map<?, ?> m) {
                val = toCamelKeyMap((Map<String, Object>) m);
            } else if (val instanceof List<?> list) {
                List<Object> converted = new ArrayList<>(list.size());
                for (Object item : list) {
                    if (item instanceof Map<?, ?> im) {
                        converted.add(toCamelKeyMap((Map<String, Object>) im));
                    } else {
                        converted.add(item);
                    }
                }
                val = converted;
            }
            out.put(key, val);
        }
        return out;
    }

    private static String snakeToCamel(String name) {
        if (StrUtil.isBlank(name) || !name.contains("_")) {
            return name;
        }
        StringBuilder sb = new StringBuilder(name.length());
        boolean upper = false;
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (c == '_') {
                upper = true;
                continue;
            }
            sb.append(upper ? Character.toUpperCase(c) : c);
            upper = false;
        }
        return sb.toString();
    }

    private static String trimSlash(String base) {
        if (StrUtil.isBlank(base)) {
            return "";
        }
        String s = base.trim();
        while (s.endsWith("/")) {
            s = s.substring(0, s.length() - 1);
        }
        return s;
    }
}
