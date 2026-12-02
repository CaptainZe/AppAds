package com.igg.common.core.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.igg.common.core.constant.BaseConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 通用业务工具（多语言文案、时间、探活）
 */
@Slf4j
public final class ToolUtils {

    private ToolUtils() {
    }

    public static String getMutiLangText(String text, String lang) {
        return getMutiLangText(mutiLangText(text), lang);
    }

    public static String getMutiLangText(Map<String, String> map, String reqLang) {
        if (CollUtil.isEmpty(map) || StrUtil.isBlank(reqLang)) {
            return "";
        }
        if (map.containsKey(reqLang)) {
            return map.get(reqLang);
        }
        return map.getOrDefault(BaseConstant.APP_LANG_DEFAULT, "");
    }

    /**
     * JSON 多语言配置转 Map，例如 {"default":"1Week","zh_CN":"..."}
     */
    public static Map<String, String> mutiLangText(String text) {
        Map<String, String> map = new LinkedHashMap<>();
        if (StringUtils.isEmpty(text)) {
            return map;
        }
        try {
            JSONObject obj = JSONUtil.parseObj(text);
            obj.forEach((key, value) -> map.put(key, value.toString()));
        } catch (Exception ignored) {
            return map;
        }
        return map;
    }

    /**
     * 当前时间（秒）
     */
    public static int getCurrentTime() {
        return (int) (System.currentTimeMillis() / 1000);
    }

    public static boolean ping(String urlName) {
        try {
            HttpURLConnection.setFollowRedirects(false);
            HttpURLConnection con = (HttpURLConnection) new URL(urlName).openConnection();
            con.setRequestMethod("HEAD");
            return con.getResponseCode() == HttpURLConnection.HTTP_OK;
        } catch (IOException e) {
            log.warn("ping failed: {}", urlName, e);
            return false;
        }
    }
}
