package com.igg.redis.config;

import com.igg.redis.config.properties.IcProperties;
import com.igg.redis.config.properties.RedisDynamicProperties;
import com.igg.redis.manager.PlusSpringCacheManager;
import org.redisson.api.RedissonClient;
import org.redisson.api.RedissonReactiveClient;
import org.redisson.api.RedissonRxClient;
import org.redisson.spring.data.connection.RedissonConnectionFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.connection.RedisConnectionFactory;

/**
 * redis 配置（多实例 Redisson、Spring Cache）
 */
@Order(Ordered.HIGHEST_PRECEDENCE)
@AutoConfiguration
@AutoConfigureBefore(name = "org.redisson.spring.starter.RedissonAutoConfiguration")
@Import(RedissonClientBeanDefinitionRegistrar.class)
@EnableCaching
@EnableConfigurationProperties({RedisDynamicProperties.class, IcProperties.class})
public class RedisConfig {

    @Bean
    @ConditionalOnMissingBean(RedisConnectionFactory.class)
    public RedissonConnectionFactory redissonConnectionFactory(@Qualifier("redissonClient") RedissonClient redissonClient) {
        return new RedissonConnectionFactory(redissonClient);
    }

    @Bean
    @Lazy
    @ConditionalOnMissingBean(RedissonReactiveClient.class)
    public RedissonReactiveClient redissonReactive(@Qualifier("redissonClient") RedissonClient redissonClient) {
        return redissonClient.reactive();
    }

    @Bean
    @Lazy
    @ConditionalOnMissingBean(RedissonRxClient.class)
    public RedissonRxClient redissonRxJava(@Qualifier("redissonClient") RedissonClient redissonClient) {
        return redissonClient.rxJava();
    }

    /**
     * 自定义缓存管理器，整合 spring-cache
     */
    @Bean
    public CacheManager cacheManager() {
        return new PlusSpringCacheManager();
    }
}
