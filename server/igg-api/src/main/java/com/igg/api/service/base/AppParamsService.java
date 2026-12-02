package com.igg.api.service.base;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.igg.api.mapper.base.AppParamsMapper;
import com.igg.common.core.constant.Constants;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.utils.JsonUtils;
import com.igg.mybatis.domain.AppParams;
import com.igg.mybatis.domain.dto.AppParamItem;
import com.igg.redis.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collections;
import java.util.List;

/**
 * 客户端参数读取（Redis 缓存，按 packageId）
 */
@RequiredArgsConstructor
@Service
public class AppParamsService extends ServiceImpl<AppParamsMapper, AppParams> implements IService<AppParams> {

    private static final TypeReference<List<AppParamItem>> PARAM_LIST_TYPE = new TypeReference<>() {};

    public AppParams getByPackageId(String packageId) {
        if (StrUtil.isBlank(packageId)) {
            return null;
        }
        String cacheKey = String.format(RedisConstant.APP_PARAMS_ITEM, packageId);
        AppParams cached = RedisUtils.getCacheObject(cacheKey);
        if (cached != null) {
            return cached.getId() == null ? null : cached;
        }
        AppParams entity = getOne(Wrappers.<AppParams>lambdaQuery()
            .eq(AppParams::getPackageId, packageId)
            .last(Constants.LIMIT_ONE));
        // 缓存空对象占位，避免穿透（id=null）
        AppParams toCache = entity != null ? entity : new AppParams();
        RedisUtils.setCacheObject(cacheKey, toCache, Duration.ofSeconds(RedisConstant.DAY_EXPIRE));
        return entity;
    }

    public List<AppParamItem> getParamListByPackageId(String packageId) {
        AppParams entity = getByPackageId(packageId);
        if (entity == null || StrUtil.isBlank(entity.getConfig())) {
            return Collections.emptyList();
        }
        List<AppParamItem> list = JsonUtils.parseObject(entity.getConfig(), PARAM_LIST_TYPE);
        return list == null ? Collections.emptyList() : list;
    }

    public void refreshCache(String packageId) {
        if (StrUtil.isNotBlank(packageId)) {
            RedisUtils.deleteObject(String.format(RedisConstant.APP_PARAMS_ITEM, packageId));
        }
    }
}
