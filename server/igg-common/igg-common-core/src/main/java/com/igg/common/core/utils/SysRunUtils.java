package com.igg.common.core.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Process run / init flags for NLB health checks and graceful stop.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SysRunUtils {

    private static volatile boolean run;
    private static volatile boolean inited;
    private static volatile boolean exit;

    public static void sysRun() {
        run = true;
        exit = false;
    }

    public static void sysStop() {
        run = false;
    }

    public static void sysExit() {
        exit = true;
        run = false;
    }

    public static void setInited() {
        inited = true;
    }

    public static boolean isRun() {
        return run && !exit;
    }

    public static boolean isInited() {
        return inited;
    }

    public static boolean isExit() {
        return exit;
    }
}
