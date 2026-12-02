package com.igg.encrypt.annotation;

import java.lang.annotation.*;

/**
 * API 加解密注解：标注接口需携带加密请求头；开启 api-decrypt 后生效
 */
@Documented
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ApiEncrypt {

    /**
     * 是否加密响应，默认 false
     */
    boolean response() default false;

}
