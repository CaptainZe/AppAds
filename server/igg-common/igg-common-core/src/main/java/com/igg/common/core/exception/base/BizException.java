package com.igg.common.core.exception.base;

import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
public class BizException extends RuntimeException{

    public static final String DEFAULT_CODE = "500";

    public static final String DEFAULT_MSG = "系统异常";

    private String code = DEFAULT_CODE;

    private String msg;

    public BizException(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public BizException(String msg) {
        this.msg = msg;
    }
}
