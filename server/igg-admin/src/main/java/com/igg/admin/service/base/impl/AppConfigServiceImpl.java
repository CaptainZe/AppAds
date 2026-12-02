package com.igg.admin.service.base.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.igg.admin.domain.bo.base.AppConfigEditBo;
import com.igg.admin.domain.bo.base.AppConfigQueryBo;
import com.igg.admin.domain.bo.base.AppConfigSaveBo;
import com.igg.admin.domain.vo.base.AppConfigVo;
import com.igg.admin.mapper.base.AppConfigMapper;
import com.igg.admin.service.base.AppConfigService;
import com.igg.common.core.utils.MapstructUtils;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.AppConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * APP 参数配置管理 Service
 */
@RequiredArgsConstructor
@Service
public class AppConfigServiceImpl implements AppConfigService {

    private final AppConfigMapper baseMapper;

    @Override
    public AppConfigVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public AppConfig queryJson(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public TableDataInfo<AppConfigVo> queryPageList(AppConfigQueryBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<AppConfig> lqw = buildQueryWrapper(bo);
        Page<AppConfigVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public AppConfig queryByPackageAndKey(String packageId, String configKey) {
        if (StrUtil.isBlank(packageId) || StrUtil.isBlank(configKey)) {
            return null;
        }
        LambdaQueryWrapper<AppConfig> lqw = Wrappers.lambdaQuery();
        lqw.eq(AppConfig::getPackageId, packageId);
        lqw.eq(AppConfig::getConfigKey, configKey);
        return baseMapper.selectOne(lqw);
    }

    @Override
    public List<AppConfigVo> queryList(AppConfigQueryBo bo) {
        return baseMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<AppConfig> buildQueryWrapper(AppConfigQueryBo bo) {
        LambdaQueryWrapper<AppConfig> lqw = Wrappers.lambdaQuery();
        lqw.eq(StrUtil.isNotBlank(bo.getPackageId()), AppConfig::getPackageId, bo.getPackageId());
        lqw.eq(bo.getType() != null, AppConfig::getType, bo.getType());
        lqw.like(StrUtil.isNotBlank(bo.getConfigKey()), AppConfig::getConfigKey, bo.getConfigKey());
        lqw.like(StrUtil.isNotBlank(bo.getConfigRemark()), AppConfig::getConfigRemark, bo.getConfigRemark());
        return lqw;
    }

    @Override
    public Boolean insertByBo(AppConfigSaveBo bo) {
        AppConfig add = MapstructUtils.convert(bo, AppConfig.class);
        return baseMapper.insert(add) > 0;
    }

    @Override
    public Boolean updateByBo(AppConfigEditBo bo) {
        AppConfig update = MapstructUtils.convert(bo, AppConfig.class);
        return baseMapper.updateById(update) > 0;
    }

    @Override
    public Boolean insertOrUpdate(AppConfig appConfig) {
        if (appConfig.getCreateTime() == null) {
            appConfig.setCreateTime(System.currentTimeMillis());
        }
        appConfig.setUpdateTime(System.currentTimeMillis());
        if (appConfig.getId() == null) {
            return baseMapper.insert(appConfig) > 0;
        }
        return baseMapper.updateById(appConfig) > 0;
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
