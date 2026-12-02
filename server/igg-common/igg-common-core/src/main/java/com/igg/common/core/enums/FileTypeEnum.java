package com.igg.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 上传文件类型
 */
@Getter
@AllArgsConstructor
public enum FileTypeEnum {
    IMAGE(1, "/image/"),
    VIDEO(2, "/video/"),
    AUDIO(3, "/voice/"),
    FILE(4, "/normal/");

    private final Integer code;
    private final String pathSegment;

    public static FileTypeEnum of(Integer code) {
        if (code == null) {
            return FILE;
        }
        for (FileTypeEnum item : values()) {
            if (item.code.equals(code)) {
                return item;
            }
        }
        return FILE;
    }
}
