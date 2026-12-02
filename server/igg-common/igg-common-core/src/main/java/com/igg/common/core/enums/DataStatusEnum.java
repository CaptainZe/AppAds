package com.igg.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 对应字典 logic_data_status
 */
@Getter
@AllArgsConstructor
public enum DataStatusEnum {
    OFF_SHELF(0, "未上架"),
    ON_SHELF(1, "上架"),
    DELETE(2, "删除"),
    ;

    private final Integer code;
    private final String message;
}
