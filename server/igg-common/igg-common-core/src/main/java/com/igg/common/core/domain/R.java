package com.igg.common.core.domain;

import com.igg.common.core.constant.HttpStatus;
import com.igg.common.core.exception.IGGException;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jboss.logging.MDC;

import java.io.Serial;
import java.io.Serializable;
import java.util.Optional;

/**
 * 响应信息主体
 *
 */
@Data
@Schema(description = "全局返回对象")
@NoArgsConstructor
public class R<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 成功
     */
    public static final int SUCCESS = 0;

    /**
     * 失败
     */
    public static final int FAIL = 1;
    @Schema(description = "服务端时间戳UTC毫秒")
    private long timestamp = System.currentTimeMillis();
    @Schema(description = "状态码(0-成功，1-失败)",name = "code",allowableValues = {"0", "1"})
    private int code;
    @Schema(description = "返回信息")
    private String msg;
    @Schema(description = "回应包数据")
    private T data;
    @Schema(description = "请求ID",name = "request_id")
    private String requestId = Optional.ofNullable(MDC.getMap())
            .map(map -> map.get("requestId"))
            .map(Object::toString).orElse("");
    public static <T> R<T> ok() {
        return restResult(null, SUCCESS, "操作成功");
    }
    public static <T> R<T> data() {
        return restResult(null, SUCCESS, "");
    }

    public static <T> R<T> ok(T data) {
        return restResult(data, SUCCESS, "操作成功");
    }

    public static <T> R<T> data(T data) {
        return restResult(data, SUCCESS, "");
    }

    public static <T> R<T> ok(String msg) {
        return restResult(null, SUCCESS, msg);
    }

    public static <T> R<T> ok(String msg, T data) {
        return restResult(data, SUCCESS, msg);
    }

    public static <T> R<T> fail() {
        return restResult(null, FAIL, "操作失败");
    }

    public static <T> R<T> fail(String msg) {
        return restResult(null, FAIL, msg);
    }

    public static <T> R<T> fail(T data) {
        return restResult(data, FAIL, "操作失败");
    }

    public static <T> R<T> fail(IGGException data) {
        return restResult(null,data.getCode(), data.getMessage());
    }

    public static <T> R<T> fail(String msg, T data) {
        return restResult(data, FAIL, msg);
    }

    public static <T> R<T> fail(int code, String msg) {
        return restResult(null, code, msg);
    }

    /**
     * 返回警告消息
     *
     * @param msg 返回内容
     * @return 警告消息
     */
    public static <T> R<T> warn(String msg) {
        return restResult(null, HttpStatus.WARN, msg);
    }

    /**
     * 返回警告消息
     *
     * @param msg 返回内容
     * @param data 数据对象
     * @return 警告消息
     */
    public static <T> R<T> warn(String msg, T data) {
        return restResult(data, HttpStatus.WARN, msg);
    }

    private static <T> R<T> restResult(T data, int code, String msg) {
        R<T> r = new R<>();
        r.setCode(code);
        r.setData(data);
        r.setMsg(msg);
        return r;
    }

    public static <T> Boolean isError(R<T> ret) {
        return !isSuccess(ret);
    }

    public static <T> Boolean isSuccess(R<T> ret) {
        return R.SUCCESS == ret.getCode();
    }
}
