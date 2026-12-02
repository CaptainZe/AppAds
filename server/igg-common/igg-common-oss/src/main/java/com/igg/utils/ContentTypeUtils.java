package com.igg.utils;

import cn.hutool.core.util.StrUtil;

import java.util.HashMap;
import java.util.Map;

public final class ContentTypeUtils {

    private static final Map<String, String> CONTENT_TYPE_MAP = new HashMap<>();

    static {
        CONTENT_TYPE_MAP.put(".jpg", "image/jpeg");
        CONTENT_TYPE_MAP.put(".jpeg", "image/jpeg");
        CONTENT_TYPE_MAP.put(".png", "image/png");
        CONTENT_TYPE_MAP.put(".gif", "image/gif");
        CONTENT_TYPE_MAP.put(".bmp", "image/bmp");
        CONTENT_TYPE_MAP.put(".webp", "image/webp");
        CONTENT_TYPE_MAP.put(".svg", "image/svg+xml");

        CONTENT_TYPE_MAP.put(".pdf", "application/pdf");
        CONTENT_TYPE_MAP.put(".doc", "application/msword");
        CONTENT_TYPE_MAP.put(".docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        CONTENT_TYPE_MAP.put(".xls", "application/vnd.ms-excel");
        CONTENT_TYPE_MAP.put(".xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        CONTENT_TYPE_MAP.put(".ppt", "application/vnd.ms-powerpoint");
        CONTENT_TYPE_MAP.put(".pptx", "application/vnd.openxmlformats-officedocument.presentationml.presentation");

        CONTENT_TYPE_MAP.put(".txt", "text/plain");
        CONTENT_TYPE_MAP.put(".html", "text/html");
        CONTENT_TYPE_MAP.put(".htm", "text/html");
        CONTENT_TYPE_MAP.put(".css", "text/css");
        CONTENT_TYPE_MAP.put(".js", "application/javascript");
        CONTENT_TYPE_MAP.put(".json", "application/json");
        CONTENT_TYPE_MAP.put(".xml", "application/xml");

        CONTENT_TYPE_MAP.put(".zip", "application/zip");
        CONTENT_TYPE_MAP.put(".rar", "application/x-rar-compressed");
        CONTENT_TYPE_MAP.put(".7z", "application/x-7z-compressed");
        CONTENT_TYPE_MAP.put(".tar", "application/x-tar");
        CONTENT_TYPE_MAP.put(".gz", "application/gzip");

        CONTENT_TYPE_MAP.put(".mp3", "audio/mpeg");
        CONTENT_TYPE_MAP.put(".wav", "audio/wav");
        CONTENT_TYPE_MAP.put(".mp4", "video/mp4");
        CONTENT_TYPE_MAP.put(".avi", "video/x-msvideo");
        CONTENT_TYPE_MAP.put(".mov", "video/quicktime");

        CONTENT_TYPE_MAP.put(".exe", "application/octet-stream");
        CONTENT_TYPE_MAP.put(".dll", "application/octet-stream");
    }

    private ContentTypeUtils() {
    }

    /**
     * 根据后缀获取 ContentType（后缀建议带点，如 {@code .png}）
     */
    public static String getContentType(String suffix) {
        if (StrUtil.isBlank(suffix)) {
            return "application/octet-stream";
        }
        return CONTENT_TYPE_MAP.getOrDefault(suffix, "application/octet-stream");
    }
}
