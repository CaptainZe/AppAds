package com.igg.api.manager;

import com.igg.common.core.utils.SysRunUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.Closeable;

/**
 * 启动时标记进程可被 NLB 探活；关闭时摘流。
 */
@Slf4j
@Component
public class StartManager implements CommandLineRunner, Closeable {

    @Override
    public void run(String... args) {
        log.info("StartManager run...");
        SysRunUtils.sysRun();
        SysRunUtils.setInited();
        log.info("SysRunUtils run & init");
    }

    @Override
    public void close() {
        log.info("StartManager close...");
        SysRunUtils.sysExit();
        SysRunUtils.sysStop();
    }
}
