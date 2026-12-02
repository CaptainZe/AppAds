package com.igg.push.manager;

import com.igg.common.core.utils.SysRunUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.Closeable;

/**
 * 程序启动标记（须早于 MessageRunner）
 */
@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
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
        SysRunUtils.sysExit(); // 退出
        SysRunUtils.sysStop();
    }
}
