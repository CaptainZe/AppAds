package com.igg.push.utils;

/**
 * 推送异步任务活跃状态工具。
 */
public final class AsyncActiveUtil {

    /**
     * 最近一次活跃时间戳。
     */
    private static volatile long lastActiveTime = System.currentTimeMillis();

    private AsyncActiveUtil() {
    }

    public static void updatePushActive() {
        lastActiveTime = System.currentTimeMillis();
    }

    /**
     * 判断推送异步任务在指定秒数内是否保持活跃。
     */
    public static boolean isActive(long seconds) {
        if (seconds <= 0) {
            return true;
        }
        return System.currentTimeMillis() - lastActiveTime <= seconds * 1000L;
    }
}
