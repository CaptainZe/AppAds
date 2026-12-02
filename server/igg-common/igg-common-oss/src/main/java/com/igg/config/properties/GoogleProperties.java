package com.igg.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "google.storage")
public class GoogleProperties {
    private Integer minutes;
    private String bucketName;
    private String path;
    private String storageDomain;
    private String agentDomain;
    private String defaultBucket;
    private String privateAgentDomain;
    private String privateBucket;
}
