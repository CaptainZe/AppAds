package com.igg.redis.config;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.igg.common.core.exception.base.BaseException;
import com.igg.redis.config.properties.RedisDynamicProperties;
import com.igg.redis.config.properties.RedissonProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.EnvironmentAware;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.env.Environment;
import org.springframework.core.type.AnnotationMetadata;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 提前按配置名注册多个 RedissonClient BeanDefinition。
 */
@Slf4j
public class RedissonClientBeanDefinitionRegistrar implements ImportBeanDefinitionRegistrar, EnvironmentAware {

    private Environment environment;

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void registerBeanDefinitions(AnnotationMetadata importingClassMetadata, BeanDefinitionRegistry registry) {
        RedisDynamicProperties properties = Binder.get(environment)
            .bind("igg", RedisDynamicProperties.class)
            .orElseGet(RedisDynamicProperties::new);
        RedissonProperties globalRedissonProperties = Binder.get(environment)
            .bind("redisson", RedissonProperties.class)
            .orElseGet(RedissonProperties::new);
        List<RedissonProperties> redis = properties.getRedis();
        if (CollUtil.isEmpty(redis)) {
            throw new BaseException("redis配置不能为空");
        }

        String primaryName = properties.getPrimary();
        if (StrUtil.isBlank(primaryName)) {
            primaryName = redis.getFirst().getName();
        }
        String finalPrimaryName = primaryName;
        if (redis.stream().noneMatch(prop -> StrUtil.equals(prop.getName(), finalPrimaryName))) {
            throw new BaseException("redis配置中未找到名称为：" + primaryName + "的配置");
        }

        Set<String> registeredNames = new HashSet<>();
        for (RedissonProperties prop : redis) {
            if (StrUtil.isBlank(prop.getName())) {
                throw new BaseException("redis配置名称不能为空");
            }
            if (StrUtil.equals(prop.getName(), "redissonClient")) {
                throw new BaseException("redis配置名称不能为redissonClient，该名称为默认RedissonClient保留别名");
            }
            if (!registeredNames.add(prop.getName())) {
                log.warn("注意：配置redis客户端名称重复，{}", prop.getName());
                continue;
            }
            if (registry.containsBeanDefinition(prop.getName())) {
                throw new BaseException("容器中已经存在beanName:" + prop.getName());
            }
            var beanDefinition = BeanDefinitionBuilder
                .genericBeanDefinition(RedissonClientFactoryBean.class)
                .addConstructorArgValue(prop)
                .addConstructorArgValue(globalRedissonProperties)
                .addConstructorArgValue(properties.getKeyPrefix())
                .getBeanDefinition();
            if (StrUtil.equals(prop.getName(), primaryName)) {
                beanDefinition.setPrimary(true);
            }
            registry.registerBeanDefinition(prop.getName(), beanDefinition);
            log.info("注册redisson定义成功 name:{} default:{}", prop.getName(), StrUtil.equals(prop.getName(), primaryName));
        }

        registry.registerAlias(primaryName, "redissonClient");
    }
}
