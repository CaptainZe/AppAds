package com.igg.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PlatformEnum {
    ANDROID(1, "android"),
    IOS(2, "ios"),
    WEB(3, "web"),
    ;

    private final Integer code;
    private final String message;
}
