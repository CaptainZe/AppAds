package com.igg.common.core.exception;

import lombok.Data;

@Data
public class IGGException extends RuntimeException{
    private int code;
    private String message;
    public IGGException(IGGExceptionCode code) {
        this.code = code.getCode();
        this.message = code.getMessage();
    }

    public IGGException(IGGExceptionCode code, String msg) {
        this.code = code.getCode();
        this.message = msg;
    }

}
