package com.igg.admin.service.base.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.igg.admin.domain.bo.base.AppVersionEditBo;
import com.igg.admin.domain.bo.base.AppVersionQueryBo;
import com.igg.admin.domain.bo.base.AppVersionSaveBo;
import com.igg.admin.domain.bo.StatusEditBo;
import com.igg.admin.domain.vo.base.AppVersionVo;
import com.igg.admin.mapper.base.AppVersionMapper;
import com.igg.admin.service.base.AppVersionService;
import com.igg.admin.service.base.PackageConfigService;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.utils.MapstructUtils;
import com.igg.common.core.utils.ToolUtils;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.AppVersion;
import com.igg.redis.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * App版本管理 Service
 */
@RequiredArgsConstructor
@Service
public class AppVersionServiceImpl implements AppVersionService {

    private final AppVersionMapper baseMapper;
    private final PackageConfigService packageConfigService;

    private void invalidateCache() {
        RedisUtils.deleteObject(RedisConstant.APP_VERSION_LIST);
    }

    @Override
    public AppVersionVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public AppVersion queryJson(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public TableDataInfo<AppVersionVo> queryPageList(AppVersionQueryBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<AppVersion> lqw = buildQueryWrapper(bo);
        Page<AppVersionVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        Map<String, String> map = packageConfigService.queryNameCache();
        result.getRecords().forEach(r -> {
            if (map.containsKey(r.getPackageName())) {
                r.setPackageName(map.get(r.getPackageName()));
            }
        });
        return TableDataInfo.build(result);
    }

    @Override
    public List<AppVersionVo> queryList(AppVersionQueryBo bo) {
        LambdaQueryWrapper<AppVersion> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<AppVersion> buildQueryWrapper(AppVersionQueryBo bo) {
        LambdaQueryWrapper<AppVersion> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getOs() != null, AppVersion::getOs, bo.getOs());
        lqw.eq(bo.getVersionId() != null, AppVersion::getVersionId, bo.getVersionId());
        lqw.eq(StrUtil.isNotBlank(bo.getClientVersion()), AppVersion::getClientVersion, bo.getClientVersion());
        lqw.like(StrUtil.isNotBlank(bo.getPackageName()), AppVersion::getPackageName, bo.getPackageName());
        lqw.eq(StrUtil.isNotBlank(bo.getTitle()), AppVersion::getTitle, bo.getTitle());
        lqw.eq(StrUtil.isNotBlank(bo.getContents()), AppVersion::getContents, bo.getContents());
        lqw.eq(bo.getBeginVersion() != null, AppVersion::getBeginVersion, bo.getBeginVersion());
        lqw.eq(bo.getEndVersion() != null, AppVersion::getEndVersion, bo.getEndVersion());
        lqw.eq(bo.getPublishTime() != null, AppVersion::getPublishTime, bo.getPublishTime());
        lqw.eq(bo.getForceUpdate() != null, AppVersion::getForceUpdate, bo.getForceUpdate());
        lqw.eq(bo.getRemindType() != null, AppVersion::getRemindType, bo.getRemindType());
        lqw.eq(bo.getUpdateMethod() != null, AppVersion::getUpdateMethod, bo.getUpdateMethod());
        lqw.eq(bo.getStatus() != null, AppVersion::getStatus, bo.getStatus());
        lqw.eq(StrUtil.isNotBlank(bo.getDownloadUrl()), AppVersion::getDownloadUrl, bo.getDownloadUrl());
        lqw.eq(StrUtil.isNotBlank(bo.getRedirectUrl()), AppVersion::getRedirectUrl, bo.getRedirectUrl());
        return lqw;
    }

    @Override
    public Boolean insertByBo(AppVersionSaveBo bo) {
        AppVersion add = MapstructUtils.convert(bo, AppVersion.class);
        // AppVersion 非 BizEntity，MetaObjectHandler 不会填 createTime；表为秒级 int
        if (add.getCreateTime() == null) {
            add.setCreateTime((long) ToolUtils.getCurrentTime());
        }
        boolean ok = baseMapper.insert(add) > 0;
        if (ok) {
            invalidateCache();
        }
        return ok;
    }

    @Override
    public Boolean updateByBo(AppVersionEditBo bo) {
        AppVersion update = MapstructUtils.convert(bo, AppVersion.class);
        boolean ok = baseMapper.updateById(update) > 0;
        if (ok) {
            invalidateCache();
        }
        return ok;
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        boolean ok = baseMapper.deleteBatchIds(ids) > 0;
        if (ok) {
            invalidateCache();
        }
        return ok;
    }

    @Override
    public Boolean updateStatusByBo(StatusEditBo bo) {
        boolean ok = baseMapper.update(Wrappers.<AppVersion>lambdaUpdate()
                .in(AppVersion::getId, bo.getIds())
                .set(AppVersion::getStatus, bo.getStatus())) > 0;
        if (ok) {
            invalidateCache();
        }
        return ok;
    }
}
