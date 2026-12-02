package com.igg;

import com.igg.common.core.config.EnvInitializer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@Slf4j
@SpringBootApplication
public class PushApplication {

    public static void main(String[] args) {
        System.setProperty("es.set.netty.runtime.available.processors", "false");
        System.setProperty("https.protocols", "TLSv1,TLSv1.1,TLSv1.2");
        log.info("协议开放成功:{}", System.getProperty("https.protocols"));
        SpringApplication application = new SpringApplication(PushApplication.class);
        application.addInitializers(new EnvInitializer());
        application.run(args);
    }

}