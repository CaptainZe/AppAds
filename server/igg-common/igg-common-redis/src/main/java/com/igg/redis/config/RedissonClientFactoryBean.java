package com.igg.redis.config;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.igg.redis.config.properties.RedissonProperties;
import com.igg.redis.handler.KeyPrefixHandler;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.redisson.codec.CompositeCodec;
import org.redisson.codec.JsonJacksonCodec;
import org.redisson.config.ClusterServersConfig;
import org.redisson.config.Config;
import org.redisson.config.SingleServerConfig;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.FactoryBean;

import java.util.Arrays;

/**
 * 根据单个 Redis 配置创建 RedissonClient。
 */
public class RedissonClientFactoryBean implements FactoryBean<RedissonClient>, BeanFactoryAware, DisposableBean {

    private final RedissonProperties properties;
    private final RedissonProperties globalProperties;
    private final String iggKeyPrefix;
    private BeanFactory beanFactory;
    private RedissonClient redissonClient;

    public RedissonClientFactoryBean(RedissonProperties properties, RedissonProperties globalProperties, String iggKeyPrefix) {
        this.properties = properties;
        this.globalProperties = globalProperties;
        this.iggKeyPrefix = iggKeyPrefix;
    }

    @Override
    public RedissonClient getObject() {
        if (redissonClient == null) {
            synchronized (this) {
                if (redissonClient == null) {
                    redissonClient = Redisson.create(buildConfig());
                }
            }
        }
        return redissonClient;
    }

    @Override
    public Class<?> getObjectType() {
        return RedissonClient.class;
    }

    @Override
    public boolean isSingleton() {
        return true;
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        this.beanFactory = beanFactory;
    }

    @Override
    public void destroy() {
        if (redissonClient != null) {
            redissonClient.shutdown();
        }
    }

    private Config buildConfig() {
        Config config = new Config();
        ObjectMapper om = beanFactory.getBean(ObjectMapper.class).copy();
        om.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        // 指定序列化输入的类型，类必须是非final修饰的。序列化时将对象全类名一起保存下来
        om.activateDefaultTyping(LaissezFaireSubTypeValidator.instance, ObjectMapper.DefaultTyping.NON_FINAL);
        JsonJacksonCodec jsonCodec = new JsonJacksonCodec(om);
        // 组合序列化 key 使用 String 内容使用通用 json 格式
        CompositeCodec codec = new CompositeCodec(StringCodec.INSTANCE, jsonCodec, jsonCodec);
        config.setCodec(codec);
        int threads = firstPositive(properties.getThreads(), globalProperties.getThreads());
        if (threads > 0) {
            config.setThreads(threads);
        }
        int nettyThreads = firstPositive(properties.getNettyThreads(), globalProperties.getNettyThreads());
        if (nettyThreads > 0) {
            config.setNettyThreads(nettyThreads);
        }
        if (properties.getIp().contains(",") && properties.getPort() == 0) {
            buildClusterServersConfig(config);
        } else {
            buildSingleServerConfig(config);
        }
        return config;
    }

    private void buildSingleServerConfig(Config config) {
        SingleServerConfig singleConfig = config.useSingleServer();
        singleConfig.setAddress("redis://" + properties.getIp() + ":" + properties.getPort());
        singleConfig.setNameMapper(new KeyPrefixHandler(effectiveKeyPrefix()));
        if (StrUtil.isNotBlank(properties.getPassword())) {
            singleConfig.setPassword(properties.getPassword());
        }
        RedissonProperties.SingleServerConfig instanceConfig = properties.getSingleServerConfig();
        RedissonProperties.SingleServerConfig globalConfig = globalProperties.getSingleServerConfig();
        if (ObjectUtil.isNull(instanceConfig) && ObjectUtil.isNull(globalConfig)) {
            return;
        }
        int timeout = firstPositive(instanceConfig == null ? 0 : instanceConfig.getTimeout(),
            globalConfig == null ? 0 : globalConfig.getTimeout());
        if (timeout > 0) {
            singleConfig.setTimeout(timeout);
        }
        String clientName = firstNotBlank(instanceConfig == null ? null : instanceConfig.getClientName(),
            globalConfig == null ? null : globalConfig.getClientName());
        if (StrUtil.isNotBlank(clientName)) {
            singleConfig.setClientName(clientName);
        }
        int idleConnectionTimeout = firstPositive(instanceConfig == null ? 0 : instanceConfig.getIdleConnectionTimeout(),
            globalConfig == null ? 0 : globalConfig.getIdleConnectionTimeout());
        if (idleConnectionTimeout > 0) {
            singleConfig.setIdleConnectionTimeout(idleConnectionTimeout);
        }
        int subscriptionConnectionPoolSize = firstPositive(instanceConfig == null ? 0 : instanceConfig.getSubscriptionConnectionPoolSize(),
            globalConfig == null ? 0 : globalConfig.getSubscriptionConnectionPoolSize());
        if (subscriptionConnectionPoolSize > 0) {
            singleConfig.setSubscriptionConnectionPoolSize(subscriptionConnectionPoolSize);
        }
        int connectionMinimumIdleSize = firstPositive(instanceConfig == null ? 0 : instanceConfig.getConnectionMinimumIdleSize(),
            globalConfig == null ? 0 : globalConfig.getConnectionMinimumIdleSize());
        if (connectionMinimumIdleSize > 0) {
            singleConfig.setConnectionMinimumIdleSize(connectionMinimumIdleSize);
        }
        int connectionPoolSize = firstPositive(instanceConfig == null ? 0 : instanceConfig.getConnectionPoolSize(),
            globalConfig == null ? 0 : globalConfig.getConnectionPoolSize());
        if (connectionPoolSize > 0) {
            singleConfig.setConnectionPoolSize(connectionPoolSize);
        }
    }

    private void buildClusterServersConfig(Config config) {
        ClusterServersConfig clusterConfig = config.useClusterServers();
        clusterConfig.addNodeAddress(toClusterNodeAddresses(properties.getIp()));
        clusterConfig.setNameMapper(new KeyPrefixHandler(effectiveKeyPrefix()));
        if (StrUtil.isNotBlank(properties.getPassword())) {
            clusterConfig.setPassword(properties.getPassword());
        }
        RedissonProperties.ClusterServersConfig instanceConfig = properties.getClusterServersConfig();
        RedissonProperties.ClusterServersConfig globalConfig = globalProperties.getClusterServersConfig();
        if (ObjectUtil.isNull(instanceConfig) && ObjectUtil.isNull(globalConfig)) {
            return;
        }
        int timeout = firstPositive(instanceConfig == null ? 0 : instanceConfig.getTimeout(),
            globalConfig == null ? 0 : globalConfig.getTimeout());
        if (timeout > 0) {
            clusterConfig.setTimeout(timeout);
        }
        String clientName = firstNotBlank(instanceConfig == null ? null : instanceConfig.getClientName(),
            globalConfig == null ? null : globalConfig.getClientName());
        if (StrUtil.isNotBlank(clientName)) {
            clusterConfig.setClientName(clientName);
        }
        int idleConnectionTimeout = firstPositive(instanceConfig == null ? 0 : instanceConfig.getIdleConnectionTimeout(),
            globalConfig == null ? 0 : globalConfig.getIdleConnectionTimeout());
        if (idleConnectionTimeout > 0) {
            clusterConfig.setIdleConnectionTimeout(idleConnectionTimeout);
        }
        int subscriptionConnectionPoolSize = firstPositive(instanceConfig == null ? 0 : instanceConfig.getSubscriptionConnectionPoolSize(),
            globalConfig == null ? 0 : globalConfig.getSubscriptionConnectionPoolSize());
        if (subscriptionConnectionPoolSize > 0) {
            clusterConfig.setSubscriptionConnectionPoolSize(subscriptionConnectionPoolSize);
        }
        int masterConnectionMinimumIdleSize = firstPositive(instanceConfig == null ? 0 : instanceConfig.getMasterConnectionMinimumIdleSize(),
            globalConfig == null ? 0 : globalConfig.getMasterConnectionMinimumIdleSize());
        if (masterConnectionMinimumIdleSize > 0) {
            clusterConfig.setMasterConnectionMinimumIdleSize(masterConnectionMinimumIdleSize);
        }
        int masterConnectionPoolSize = firstPositive(instanceConfig == null ? 0 : instanceConfig.getMasterConnectionPoolSize(),
            globalConfig == null ? 0 : globalConfig.getMasterConnectionPoolSize());
        if (masterConnectionPoolSize > 0) {
            clusterConfig.setMasterConnectionPoolSize(masterConnectionPoolSize);
        }
        int slaveConnectionMinimumIdleSize = firstPositive(instanceConfig == null ? 0 : instanceConfig.getSlaveConnectionMinimumIdleSize(),
            globalConfig == null ? 0 : globalConfig.getSlaveConnectionMinimumIdleSize());
        if (slaveConnectionMinimumIdleSize > 0) {
            clusterConfig.setSlaveConnectionMinimumIdleSize(slaveConnectionMinimumIdleSize);
        }
        int slaveConnectionPoolSize = firstPositive(instanceConfig == null ? 0 : instanceConfig.getSlaveConnectionPoolSize(),
            globalConfig == null ? 0 : globalConfig.getSlaveConnectionPoolSize());
        if (slaveConnectionPoolSize > 0) {
            clusterConfig.setSlaveConnectionPoolSize(slaveConnectionPoolSize);
        }
        var readMode = ObjectUtil.defaultIfNull(instanceConfig == null ? null : instanceConfig.getReadMode(),
            globalConfig == null ? null : globalConfig.getReadMode());
        if (ObjectUtil.isNotNull(readMode)) {
            clusterConfig.setReadMode(readMode);
        }
        var subscriptionMode = ObjectUtil.defaultIfNull(instanceConfig == null ? null : instanceConfig.getSubscriptionMode(),
            globalConfig == null ? null : globalConfig.getSubscriptionMode());
        if (ObjectUtil.isNotNull(subscriptionMode)) {
            clusterConfig.setSubscriptionMode(subscriptionMode);
        }
    }

    private String[] toClusterNodeAddresses(String ipList) {
        if (StrUtil.isBlank(ipList)) {
            throw new IllegalArgumentException("Cluster redis ip must not be blank");
        }
        String[] addresses = Arrays.stream(ipList.split(","))
            .map(String::trim)
            .filter(StrUtil::isNotBlank)
            .map(this::normalizeRedisAddress)
            .toArray(String[]::new);
        if (addresses.length == 0) {
            throw new IllegalArgumentException("Cluster redis ip is invalid: " + ipList);
        }
        return addresses;
    }

    private String normalizeRedisAddress(String address) {
        if (address.startsWith("redis://") || address.startsWith("rediss://")) {
            return address;
        }
        return "redis://" + address;
    }

    private String effectiveKeyPrefix() {
        return firstNotBlank(properties.getKeyPrefix(), globalProperties.getKeyPrefix(), iggKeyPrefix);
    }

    private int firstPositive(int first, int second) {
        return first > 0 ? first : second;
    }

    private String firstNotBlank(String... values) {
        for (String value : values) {
            if (StrUtil.isNotBlank(value)) {
                return value;
            }
        }
        return null;
    }
}
