package com.igg.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum YesOrNoEnum {
    NO(0, "否"),
    YES(1, "是"),
    ;

    private final Integer code;
    private final String message;
}
