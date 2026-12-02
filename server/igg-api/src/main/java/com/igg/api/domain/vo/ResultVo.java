package com.igg.api.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "返回结果")
public class ResultVo<T> {
    @Schema(description = "结果",name = "result")
    private T result;

    public static <T> ResultVo<T> data(T result) {
        ResultVo<T> r = new ResultVo<>();
        r.setResult(result);
        return r;
    }
}
