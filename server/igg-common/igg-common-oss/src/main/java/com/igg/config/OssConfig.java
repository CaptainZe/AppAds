package com.igg.config;

import com.igg.config.properties.GoogleProperties;
import com.igg.core.OssClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@EnableConfigurationProperties({GoogleProperties.class})
public class OssConfig {

    @Bean
    public OssClient ossClient(GoogleProperties googleProperties) {
        return new OssClient(googleProperties);
    }
}
