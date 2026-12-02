package com.igg.common.core.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * API 业务错误码
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IGGExceptionCode {
    private int code;
    private String message;

    /* ========== 网关：请求头 / 验签 ========== */
    public static final IGGExceptionCode BASE_ERROR = new IGGExceptionCode(-1, "基础参数不能为空");
    public static final IGGExceptionCode VERIFY_ERROR = new IGGExceptionCode(-2, "签名验证失败");
    public static final IGGExceptionCode PACKAGE_NAME_ERROR = new IGGExceptionCode(-3, "找不到对应的包名");
    public static final IGGExceptionCode BASE_PARSE_ERROR = new IGGExceptionCode(-4, "基础参数请求异常");

    /* ========== Token ========== */
    public static final IGGExceptionCode TOKEN_VERIFY_ERROR = new IGGExceptionCode(-107, "token验证失败");
    public static final IGGExceptionCode TOKEN_TIMEOUT = new IGGExceptionCode(-107, "token过期");

    /* ========== 业务通用 ========== */
    public static final IGGExceptionCode REQUEST_PARAM_ERROR = new IGGExceptionCode(-100, "请求参数错误");
    public static final IGGExceptionCode LOGIC_ERROR_USER_NOT_FOUND = new IGGExceptionCode(-200, "无效的用户");
}
