package com.igg.common.core.helper;

import com.igg.common.core.domain.model.HeaderRequest;

public class LoginApiHelper {

    private static final ThreadLocal<HeaderRequest> CONTEXT = new ThreadLocal<>();
    public static void setHeaderRequest(HeaderRequest headerRequest) {
        CONTEXT.set(headerRequest);
    }
    public static HeaderRequest getHeaderRequest() {
        return CONTEXT.get();
    }
    public static void clear() {
        CONTEXT.remove();
    }
    public static String getDeviceId() {
        return CONTEXT.get().getDeviceId();
    }

    public static int getOs() {
        return CONTEXT.get().getOs();
    }
    public static int getAppId() {
        return CONTEXT.get().getAppId();
    }

    public static String getDeviceModel() {
        return CONTEXT.get().getDeviceModel();
    }

    public static String getAppLang() {
        return CONTEXT.get().getAppLang();
    }

    public static String getSysLang() {
        return CONTEXT.get().getSysLang();
    }

    public static String getAppVersion() {
        return CONTEXT.get().getAppVersion();
    }

    public static String getSysVersion() {
        return CONTEXT.get().getSysVersion();
    }

    public static String getVersionName() {
        return CONTEXT.get().getVersionName();
    }

    public static String getChannel() {
        return CONTEXT.get().getChannel();
    }

    public static String getTimeZone() {
        return CONTEXT.get().getTimeZone();
    }

    public static String getNetworkType() {
        return CONTEXT.get().getNetworkType();
    }

    public static String getPackageName() {
        return CONTEXT.get().getPackageName();
    }

    public static String getIp() {
        return CONTEXT.get().getIp();
    }

    public static String getGuid() {
        return CONTEXT.get().getGuid();
    }

    public static Long getUserId() {
        return CONTEXT.get().getUserId();
    }

    public static int getIsNewUser() {
        return CONTEXT.get().getIsNewUser();
    }

    public static String getToken() {
        return CONTEXT.get().getToken();
    }

    public static int getAppVersionInt() {
        return CONTEXT.get().getAppVersionInt();
    }
}
