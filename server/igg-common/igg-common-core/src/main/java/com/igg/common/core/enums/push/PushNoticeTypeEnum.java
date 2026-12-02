package com.igg.common.core.enums.push;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * 推送方式：通知 / 透传
 */
@Getter
@AllArgsConstructor
public enum PushNoticeTypeEnum {

    NOTIFICATION(0, "通知"),
    TRANSMISSION(1, "透传"),
    ;

    private final Integer code;
    private final String message;

    public static String getMsg(Integer code) {
        PushNoticeTypeEnum type = getByCode(code);
        return type == null ? StringUtils.EMPTY : type.getMessage();
    }

    public static PushNoticeTypeEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (PushNoticeTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
