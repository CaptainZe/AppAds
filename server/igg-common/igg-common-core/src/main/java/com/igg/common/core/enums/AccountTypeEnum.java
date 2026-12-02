package com.igg.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 账号类型枚举
 */
@Getter
@AllArgsConstructor
public enum AccountTypeEnum {
    VISITOR(0, "游客"),
    EMAIL(1, "email"),
    FACEBOOK(2, "facebook"),
    GOOGLE(3, "google");

    private final Integer code;
    private final String message;
}
