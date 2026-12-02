package com.igg;

import com.igg.common.core.config.EnvInitializer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.metrics.buffering.BufferingApplicationStartup;

/**
 * 启动程序
 */
@Slf4j
@SpringBootApplication
public class AdminApplication {

    public static void main(String[] args) {
        try {
            SpringApplication application = new SpringApplication(AdminApplication.class);
            application.setApplicationStartup(new BufferingApplicationStartup(2048));
            application.addInitializers(new EnvInitializer());
            application.run(args);
            log.info("(♥◠‿◠)ﾉﾞ  admin启动成功   ლ(´ڡ`ლ)ﾞ");
        }catch (Exception e){
            log.error("启动失败",e);
        }
    }
}
