package com.igg.common.core.domain.push;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * Datastats / analytics header carried with a push receipt event.
 */
@Data
public class Header implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String packageId;
    private String deviceId;
    /** Accepts Integer (APNS path) or Long (FCM path) */
    private Number userId;
    private Integer os;
    private String appLang;
    private String appVersion;
    private String sysVersion;
    private String ip;
    private String deviceModel;
    private String sysLang;
    private String channel;
}
