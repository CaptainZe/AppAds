package com.igg.admin.service.base.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.igg.admin.domain.bo.base.PackageConfigEditBo;
import com.igg.admin.domain.bo.base.PackageConfigQueryBo;
import com.igg.admin.domain.bo.base.PackageConfigSaveBo;
import com.igg.admin.domain.vo.base.PackageConfigVo;
import com.igg.admin.mapper.base.PackageConfigMapper;
import com.igg.admin.service.base.PackageConfigService;
import com.igg.common.core.constant.BaseConstant;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.utils.MapstructUtils;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.PackageConfig;
import com.igg.redis.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Service
public class PackageConfigServiceImpl implements PackageConfigService {

    private static final String SELECT_CACHE_KEY = RedisConstant.PACKAGE_INFO_LIST + "_admin_select";

    private final PackageConfigMapper baseMapper;

    private void invalidateCache() {
        RedisUtils.deleteObject(RedisConstant.PACKAGE_INFO_LIST);
        RedisUtils.deleteObject(SELECT_CACHE_KEY);
    }

    @Override
    public PackageConfigVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public PackageConfig queryJson(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public TableDataInfo<PackageConfigVo> queryPageList(PackageConfigQueryBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<PackageConfig> lqw = buildQueryWrapper(bo);
        Page<PackageConfigVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public List<PackageConfigVo> queryList(PackageConfigQueryBo bo) {
        return baseMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<PackageConfig> buildQueryWrapper(PackageConfigQueryBo bo) {
        LambdaQueryWrapper<PackageConfig> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getPlatform() != null, PackageConfig::getPlatform, bo.getPlatform());
        lqw.like(StrUtil.isNotBlank(bo.getPackageName()), PackageConfig::getPackageName, bo.getPackageName());
        lqw.eq(StrUtil.isNotBlank(bo.getPackageId()), PackageConfig::getPackageId, bo.getPackageId());
        return lqw;
    }

    @Override
    public Boolean insertByBo(PackageConfigSaveBo bo) {
        PackageConfig add = MapstructUtils.convert(bo, PackageConfig.class);
        boolean ok = baseMapper.insert(add) > 0;
        invalidateCache();
        return ok;
    }

    @Override
    public Boolean updateByBo(PackageConfigEditBo bo) {
        PackageConfig update = MapstructUtils.convert(bo, PackageConfig.class);
        boolean ok = baseMapper.updateById(update) > 0;
        invalidateCache();
        return ok;
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        boolean ok = baseMapper.deleteBatchIds(ids) > 0;
        invalidateCache();
        return ok;
    }

    private List<PackageConfigVo> loadSelectCache() {
        List<PackageConfigVo> cached = RedisUtils.getCacheObject(SELECT_CACHE_KEY);
        if (cached != null) {
            return cached;
        }
        List<PackageConfigVo> list = baseMapper.selectVoList();
        RedisUtils.setCacheObject(SELECT_CACHE_KEY, list, Duration.ofSeconds(RedisConstant.DAY_EXPIRE));
        return list;
    }

    @Override
    public List<PackageConfigVo> querySelect() {
        return loadSelectCache();
    }

    @Override
    public Map<String, String> queryNameCache() {
        Map<String, String> map = new HashMap<>();
        List<PackageConfigVo> list = loadSelectCache();
        if (CollUtil.isNotEmpty(list)) {
            for (PackageConfigVo vo : list) {
                map.put(vo.getPackageName(), vo.getPackageAlias());
            }
        }
        return map;
    }

    @Override
    public Map<String, String> queryIdCache() {
        Map<String, String> map = new HashMap<>();
        List<PackageConfigVo> list = loadSelectCache();
        if (CollUtil.isNotEmpty(list)) {
            for (PackageConfigVo vo : list) {
                map.put(vo.getPackageId(), vo.getPackageAlias());
            }
        }
        return map;
    }

    private PackageConfigVo genAllPackageConfigVo() {
        PackageConfigVo vo = new PackageConfigVo();
        vo.setPackageId(BaseConstant.PACKAGE_ALL);
        vo.setPackageName(BaseConstant.PACKAGE_ALL);
        vo.setPackageAlias("ALL");
        return vo;
    }

    @Override
    public List<PackageConfigVo> querySelectWithAll() {
        List<PackageConfigVo> allList = new ArrayList<>();
        allList.add(genAllPackageConfigVo());
        List<PackageConfigVo> cacheList = loadSelectCache();
        if (!CollectionUtils.isEmpty(cacheList)) {
            allList.addAll(cacheList);
        }
        return allList;
    }
}