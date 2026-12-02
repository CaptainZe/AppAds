package com.igg.redis.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix="ic")
public class IcProperties {
    private String roomId = "";
    private String userId = "";
    private String projectId = "";
}