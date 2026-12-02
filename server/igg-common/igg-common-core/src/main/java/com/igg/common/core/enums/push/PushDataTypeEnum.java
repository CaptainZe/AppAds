package com.igg.common.core.enums.push;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * 业务推送数据类型（对齐 app-vd 裁剪：仅 HOT / EDGING / RECALL）。
 */
@Getter
@AllArgsConstructor
public enum PushDataTypeEnum {

    /** 热门视频 */
    HOT(1, "热门视频"),
    /** 擦边视频 */
    EDGING(2, "擦边视频"),
    /** 召回推送 */
    RECALL(3, "召回推送"),
    ;

    private final Integer code;
    private final String message;

    public static String getMsg(Integer code) {
        PushDataTypeEnum type = getByCode(code);
        return type == null ? StringUtils.EMPTY : type.getMessage();
    }

    public static PushDataTypeEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (PushDataTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
