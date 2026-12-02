package com.igg.redis.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@Data
@ConfigurationProperties(prefix="igg")
public class RedisDynamicProperties {
	private List<RedissonProperties> redis;
    private String keyPrefix;
    private String primary;
}
