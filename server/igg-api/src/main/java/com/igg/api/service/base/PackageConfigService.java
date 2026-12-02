package com.igg.api.service.base;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.igg.api.mapper.base.PackageConfigMapper;
import com.igg.api.utils.DomainUtil;
import com.igg.common.core.constant.RedisConstant;
import com.igg.mybatis.domain.PackageConfig;
import com.igg.redis.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Package config service with Redis cache.
 * Cache key: RedisConstant.PACKAGE_INFO_LIST (TTL 1 day). Admin write must delete this key.
 */
@RequiredArgsConstructor
@Service
public class PackageConfigService extends ServiceImpl<PackageConfigMapper, PackageConfig> implements IService<PackageConfig> {

    private Map<String, PackageConfig> loadIndex() {
        List<PackageConfig> list = RedisUtils.getCacheObject(RedisConstant.PACKAGE_INFO_LIST);
        if (list == null) {
            list = list();
            RedisUtils.setCacheObject(RedisConstant.PACKAGE_INFO_LIST, list, Duration.ofSeconds(RedisConstant.DAY_EXPIRE));
        }
        Map<String, PackageConfig> map = new HashMap<>();
        for (PackageConfig item : list) {
            if (StrUtil.isNotBlank(item.getPackageName())) {
                map.put(item.getPackageName(), item);
            }
            if (StrUtil.isNotBlank(item.getPackageId())) {
                map.put(item.getPackageId(), item);
            }
        }
        return map;
    }

    public void refreshCache() {
        RedisUtils.deleteObject(RedisConstant.PACKAGE_INFO_LIST);
    }

    public PackageConfig getPackageConfig(String packageName) {
        return loadIndex().get(packageName);
    }

    public String getServerKey(String packageName) {
        PackageConfig packageConfig = loadIndex().get(packageName);
        return packageConfig != null ? packageConfig.getServerKey() : null;
    }

    public String getPackageId(String packageName) {
        PackageConfig packageConfig = loadIndex().get(packageName);
        return packageConfig != null ? packageConfig.getPackageId() : null;
    }

    public Integer getAppId(String packageName) {
        PackageConfig packageConfig = loadIndex().get(packageName);
        if (packageConfig == null || StrUtil.isBlank(packageConfig.getPackageId())) {
            return null;
        }
        try {
            return Integer.valueOf(packageConfig.getPackageId());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public String getPackageName(String packageId) {
        Optional<Map.Entry<String, PackageConfig>> first = loadIndex().entrySet().stream()
            .filter(entry -> Objects.equals(entry.getValue().getPackageId(), packageId))
            .findFirst();
        return first.map(Map.Entry::getValue).map(PackageConfig::getPackageName).orElse(null);
    }

    /**
     * 告警展示用：别名(packageId)；无别名则退回 packageId(packageId)
     */
    public String formatPackageLabel(String packageId) {
        if (StrUtil.isBlank(packageId)) {
            return "-";
        }
        PackageConfig conf = loadIndex().get(packageId.trim());
        String alias = conf != null && StrUtil.isNotBlank(conf.getPackageAlias())
            ? conf.getPackageAlias().trim()
            : packageId.trim();
        return alias + "(" + packageId.trim() + ")";
    }

    public String transferStaticGcsDomain(String url, String packageName) {
        if (StrUtil.isBlank(url) || StrUtil.isBlank(packageName) || !DomainUtil.isStaticCdnUrl(url)) {
            return url;
        }
        PackageConfig packageConfig = getPackageConfig(packageName);
        if (Objects.isNull(packageConfig) || StrUtil.isBlank(packageConfig.getGcsDomain())) {
            return url;
        }
        return DomainUtil.replaceGcsDomain(url, packageConfig.getGcsDomain());
    }

    public boolean checkDomainNotExists(String domain) {
        Collection<PackageConfig> list = loadIndex().values();
        for (PackageConfig item : list) {
            if (StrUtil.isNotBlank(item.getGcsDomain()) && domain.startsWith(item.getGcsDomain())) {
                return false;
            }
        }
        return true;
    }

    public String transferDomain(String url, String packageName, boolean check) {
        if (StrUtil.isBlank(url) || StrUtil.isBlank(packageName)) {
            return url;
        }
        PackageConfig packageConfig = getPackageConfig(packageName);
        if (Objects.isNull(packageConfig) || StrUtil.isBlank(packageConfig.getGcsDomain())) {
            return url;
        }
        return DomainUtil.replaceGcsDomain(url, packageConfig.getGcsDomain(), check);
    }
}
