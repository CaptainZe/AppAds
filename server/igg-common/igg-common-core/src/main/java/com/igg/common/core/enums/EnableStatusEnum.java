package com.igg.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * 通用启用状态：1 启用 / 0 停用（跨业务表 status 字段）
 */
@Getter
@AllArgsConstructor
public enum EnableStatusEnum {

    DISABLE(0, "停用"),
    ENABLE(1, "启用"),
    ;

    private final Integer code;
    private final String message;

    public static String getMsg(Integer code) {
        EnableStatusEnum status = getByCode(code);
        return status == null ? StringUtils.EMPTY : status.getMessage();
    }

    public static EnableStatusEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (EnableStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
