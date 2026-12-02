package com.igg.common.core.enums.push;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * 推送业务启用状态（biz_notice_* .status）
 */
@Getter
@AllArgsConstructor
public enum NoticeEnableStatusEnum {

    DISABLE(0, "停用"),
    ENABLE(1, "启用"),
    ;

    private final Integer code;
    private final String message;

    public static String getMsg(Integer code) {
        NoticeEnableStatusEnum status = getByCode(code);
        return status == null ? StringUtils.EMPTY : status.getMessage();
    }

    public static NoticeEnableStatusEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (NoticeEnableStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
