package com.igg.common.core.config;

import com.igg.common.core.config.properties.ThreadPoolProperties;
import com.igg.common.core.utils.Threads;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 线程池配置
 *
 **/
@Slf4j
@AutoConfiguration
@EnableConfigurationProperties(ThreadPoolProperties.class)
public class ThreadPoolConfig {
    private ExecutorService executorService;
    @Bean
    public ExecutorService virtualThreadExecutor() {
        ExecutorService executorService = Executors.newVirtualThreadPerTaskExecutor();
        this.executorService = executorService;
        return executorService;
    }
    /**
     * 销毁事件
     */
    @PreDestroy
    public void destroy() {
        try {
            log.info("====关闭虚拟线程池====");
            Threads.shutdownAndAwaitTermination(executorService);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

}
