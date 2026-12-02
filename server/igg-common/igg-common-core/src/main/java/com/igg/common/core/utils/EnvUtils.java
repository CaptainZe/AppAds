package com.igg.common.core.utils;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

/**
 * 运行环境工具类
 */
@Slf4j
public class EnvUtils {
    // 生产环境标识
    private final static String ENV_PROD = "prod";
    private final static String ENV_DEV = "dev";
    private final static String ENV_DEBUG = "debug";

    /**
     * 环境标识
     * -- GETTER --
     *  获取当前环境
     */
    @Getter
    private static String env;

    public static void setEnv(String environment) {
        env = environment;
        log.info("EnvUtils initialized with environment: {}", environment);
    }

    /**
     * 是否为生产环境
     */
    public static boolean isProd() {
        return Objects.equals(env, ENV_PROD);
    }

    public static boolean isDev() {
        return Objects.equals(env, ENV_DEV);
    }

    /**
     * 是否内网环境
     */
    public static boolean isNotProd() {
        return !Objects.equals(env, ENV_PROD);
    }

    public static boolean isDebug() {
        return Objects.equals(env, ENV_DEBUG);
    }
}