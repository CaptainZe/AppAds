package com.igg.common.core.annotation;

import java.lang.annotation.*;

/**
 * 不校验token注解
 *
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface TokenPass {
}
