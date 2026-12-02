package com.igg.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 账号类型枚举
 */
@Getter
@AllArgsConstructor
public enum UserTypeEnum {
    NATURE(0, "自然用户"),
    AD(1, "广告用户");

    private final Integer code;
    private final String message;

    public static Integer getByType(Integer type) {
        if (type != null) {
            for (UserTypeEnum userType : UserTypeEnum.values()) {
                if (userType.getCode().equals(type)) {
                    return userType.getCode();
                }
            }
        }
        return UserTypeEnum.NATURE.getCode();
    }
}
