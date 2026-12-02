package com.igg.api.service.base;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.igg.api.mapper.base.AppVersionMapper;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.enums.DataStatusEnum;
import com.igg.common.core.utils.ToolUtils;
import com.igg.mybatis.domain.AppVersion;
import com.igg.redis.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * App 版本读取（Redis 缓存全表列表，筛选逻辑对齐 AVM）
 */
@RequiredArgsConstructor
@Service
public class AppVersionService extends ServiceImpl<AppVersionMapper, AppVersion> implements IService<AppVersion> {

    /** 包名为 default 的通用配置 */
    private static final String PACKAGE_DEFAULT = "default";

    /**
     * 按 os / 客户端内部版本号 / 包名查找可用的更新版本
     */
    public AppVersion getNewVersion(Integer os, Long versionId, String packageName) {
        if (os == null || versionId == null) {
            return null;
        }
        List<AppVersion> versionList = listCached();
        if (CollUtil.isEmpty(versionList)) {
            return null;
        }
        long now = ToolUtils.getCurrentTime();
        return versionList.stream()
                .filter(v -> matchVersion(now, os, versionId, packageName, v))
                .max(Comparator.comparing(AppVersion::getVersionId, Comparator.nullsLast(Long::compareTo)))
                .orElse(null);
    }

    public void refreshCache() {
        RedisUtils.deleteObject(RedisConstant.APP_VERSION_LIST);
    }

    private List<AppVersion> listCached() {
        List<AppVersion> cached = RedisUtils.getCacheObject(RedisConstant.APP_VERSION_LIST);
        if (cached != null) {
            return cached;
        }
        List<AppVersion> list = list();
        List<AppVersion> toCache = list != null ? list : new ArrayList<>();
        RedisUtils.setCacheObject(RedisConstant.APP_VERSION_LIST, toCache, Duration.ofSeconds(RedisConstant.DAY_EXPIRE));
        return toCache;
    }

    private boolean matchVersion(long now, Integer os, Long versionId, String packageName, AppVersion appVersion) {
        if (appVersion == null) {
            return false;
        }
        if (!Objects.equals(appVersion.getStatus(), DataStatusEnum.ON_SHELF.getCode())) {
            return false;
        }
        if (!Objects.equals(appVersion.getOs(), os)) {
            return false;
        }
        String pkg = appVersion.getPackageName();
        if (!PACKAGE_DEFAULT.equals(pkg) && (StrUtil.isBlank(packageName) || !packageName.equals(pkg))) {
            return false;
        }
        if (appVersion.getPublishTime() == null || appVersion.getPublishTime() >= now) {
            return false;
        }
        if (appVersion.getVersionId() == null || appVersion.getVersionId() <= versionId) {
            return false;
        }
        if (appVersion.getBeginVersion() != null && versionId < appVersion.getBeginVersion()) {
            return false;
        }
        if (appVersion.getEndVersion() != null && versionId > appVersion.getEndVersion()) {
            return false;
        }
        return true;
    }
}
