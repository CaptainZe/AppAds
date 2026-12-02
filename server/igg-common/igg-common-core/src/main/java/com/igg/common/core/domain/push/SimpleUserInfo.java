package com.igg.common.core.domain.push;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * Lightweight user/device snapshot attached to a push payload.
 */
@Data
public class SimpleUserInfo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Device id */
    private String deviceId;

    /** User id (uin) */
    private Integer uin;

    /** Platform / OS code (1-Android 2-iOS …) */
    private Integer os;

    /** App language */
    private String appLang;

    /** App version code */
    private Long appVersion;

    /** System version */
    private String sysVersion;
}
