package com.igg.api.utils;

import cn.hutool.core.util.StrUtil;
import com.igg.common.core.constant.BaseConstant;

/**
 * GCS / CDN URL domain replace (keeps @Domain annotation usage).
 * Aligns with AVM ToolUtils.replaceGcsDomain but avoids replacing arbitrary hosts.
 */
public class DomainUtil {

    public static final String STATIC_CDN_URL_PREFIX = "https://static.";
    private static final String GCS_HTTPS = BaseConstant.STORAGE_DOMAIN;
    private static final String GCS_HTTP = BaseConstant.STORAGE_DOMAIN.replace("https://", "http://");

    public static boolean isStaticCdnUrl(String url) {
        return StrUtil.isNotBlank(url) && url.startsWith(STATIC_CDN_URL_PREFIX);
    }

    public static boolean isOfficialGcsUrl(String url) {
        return StrUtil.isNotBlank(url)
            && (url.startsWith(GCS_HTTPS) || url.startsWith(GCS_HTTP));
    }

    /**
     * Replace storage/CDN host with package gcsDomain when URL is a known object URL.
     */
    public static String replaceGcsDomain(String url, String gcsDomain) {
        if (StrUtil.isBlank(url)) {
            return url;
        }
        if (StrUtil.isBlank(gcsDomain)) {
            return url;
        }
        if (url.startsWith(gcsDomain)) {
            return url;
        }
        if (url.startsWith(GCS_HTTPS)) {
            return gcsDomain + url.substring(GCS_HTTPS.length());
        }
        if (url.startsWith(GCS_HTTP)) {
            return gcsDomain + url.substring(GCS_HTTP.length());
        }
        if (isStaticCdnUrl(url) || looksLikeHttpUrl(url) && hostMatchesCdn(url)) {
            return replaceHostKeepPath(url, gcsDomain);
        }
        return url;
    }

    /**
     * When check=true, only replace official GCS / static CDN / already-known gcsDomain URLs.
     */
    public static String replaceGcsDomain(String url, String gcsDomain, boolean check) {
        if (StrUtil.isBlank(url) || StrUtil.isBlank(gcsDomain)) {
            return url;
        }
        if (url.startsWith(gcsDomain) || isOfficialGcsUrl(url) || isStaticCdnUrl(url)) {
            return replaceGcsDomain(url, gcsDomain);
        }
        if (check) {
            return url;
        }
        return replaceHostKeepPath(url, gcsDomain);
    }

    private static boolean looksLikeHttpUrl(String url) {
        return url.startsWith("http://") || url.startsWith("https://");
    }

    private static boolean hostMatchesCdn(String url) {
        String cdn = BaseConstant.CDN_DOMAIN;
        return StrUtil.isNotBlank(cdn) && url.startsWith(cdn);
    }

    private static String replaceHostKeepPath(String url, String domain) {
        int schemeIdx = url.indexOf("://");
        if (schemeIdx < 0) {
            return url;
        }
        int pathIdx = url.indexOf('/', schemeIdx + 3);
        if (pathIdx < 0) {
            return domain;
        }
        return domain + url.substring(pathIdx);
    }
}
