package com.igg.common.core.domain.model;

import cn.hutool.core.util.StrUtil;
import lombok.Data;

import java.util.Objects;

@Data
public class HeaderRequest {
    private String deviceId;
    private int os;
    private String deviceModel;
    private String appLang;
    private String sysLang;
    private String appVersion;
    private String sysVersion;
    private String versionName;
    private String channel;
    private String networkType;
    private String packageName;
    private String guid;
    private String timeZone;

    private String ip;
    private Long userId;
    private int isNewUser;
    private Integer appId;
    private int appVersionInt;
    private String token;

    public void transferAppVersion() {
    	if (StrUtil.isNotBlank(appVersion)) {
            try {
                appVersionInt = Integer.parseInt(appVersion);
            } catch (NumberFormatException ignore) {
            }
        }
    }

    public void setAppLang(String appLang) {
    	this.appLang = langHandle(appLang);
    }

    public static String langHandle(String appLang) {
        if(Objects.equals("es_la",appLang)){
            return "es";
        }
        return appLang;
    }
}
