package com.igg.push.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.igg.mybatis.domain.PackageConfig;
import com.igg.push.mapper.PackageConfigMapper;
import jakarta.annotation.PostConstruct;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * 分包配置（推送侧缓存）。
 */
@RequiredArgsConstructor
@Service
public class PackageConfigService extends ServiceImpl<PackageConfigMapper, PackageConfig> implements IService<PackageConfig> {

    private LoadingCache<String, Map<String, PackageConfig>> packageCache;
    public static final String DEF_KEY = "def";

    @PostConstruct
    public void init() {
        packageCache = CacheBuilder.newBuilder()
                .initialCapacity(10)
                .maximumSize(10)
                .expireAfterWrite(10, TimeUnit.MINUTES)
                .build(new CacheLoader<>() {
                    @NotNull
                    @Override
                    public Map<String, PackageConfig> load(@NotNull String key) {
                        List<PackageConfig> list = list();
                        Map<String, PackageConfig> map = new HashMap<>();
                        list.forEach(item -> {
                            map.put(item.getPackageName(), item);
                            map.put(item.getPackageId(), item);
                        });
                        return map;
                    }
                });
        packageCache.refresh(DEF_KEY);
    }

    public void refreshCache() {
        packageCache.refresh(DEF_KEY);
    }

    public PackageConfig getPackageConfig(String packageName) {
        return packageCache.getUnchecked(DEF_KEY).get(packageName);
    }

    public String getServerKey(String packageName) {
        PackageConfig packageConfig = packageCache.getUnchecked(DEF_KEY).get(packageName);
        return packageConfig != null ? packageConfig.getServerKey() : null;
    }

    public PackageConfig getPackageById(String packageId) {
        return packageCache.getUnchecked(DEF_KEY).get(packageId);
    }

    public Integer getAppId(String packageName) {
        PackageConfig packageConfig = packageCache.getUnchecked(DEF_KEY).get(packageName);
        return packageConfig != null ? Integer.valueOf(packageConfig.getPackageId()) : null;
    }

    public String getPackageName(String packageId) {
        Optional<Map.Entry<String, PackageConfig>> first = packageCache.getUnchecked(DEF_KEY).entrySet().stream()
                .filter(entry -> entry.getValue().getPackageId().equals(packageId))
                .findFirst();
        return first.map(Map.Entry::getValue).map(PackageConfig::getPackageName).orElse(null);
    }
}
