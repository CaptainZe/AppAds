package com.igg.admin.service.ads.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.igg.admin.domain.bo.ads.AdsUserControlEditBo;
import com.igg.admin.domain.bo.ads.AdsUserControlQueryBo;
import com.igg.admin.domain.bo.ads.AdsUserControlSaveBo;
import com.igg.admin.domain.vo.ads.AdsRedisMarkVo;
import com.igg.admin.domain.vo.ads.AdsUserControlVo;
import com.igg.admin.domain.vo.base.PackageConfigVo;
import com.igg.admin.service.ads.AdsUserControlService;
import com.igg.admin.service.base.PackageConfigService;
import com.igg.common.core.constant.BaseConstant;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.enums.UserTypeEnum;
import com.igg.common.core.exception.base.BaseException;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.ads.AdsUserControl;
import com.igg.mybatis.mapper.ads.AdsUserControlMapper;
import com.igg.redis.utils.AdsMarkRedisHelper;
import com.igg.redis.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 广告用户控制
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class AdsUserControlServiceImpl implements AdsUserControlService {

    private static final int DEFAULT_THRESHOLD = 20;

    private final AdsUserControlMapper baseMapper;
    private final PackageConfigService packageConfigService;
    private final AdsMarkRedisHelper adsMarkRedisHelper;

    private void invalidateCache() {
        RedisUtils.deleteObject(RedisConstant.ADS_USER_CONTROL_MAP);
        log.info("[ads-user-control] 刷新缓存");
    }

    @Override
    public AdsUserControlVo queryById(Long id) {
        return toVo(baseMapper.selectById(id));
    }

    @Override
    public AdsUserControl queryJson(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public TableDataInfo<AdsUserControlVo> queryPageList(AdsUserControlQueryBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<AdsUserControl> lqw = buildQueryWrapper(bo);
        Page<AdsUserControl> result = baseMapper.selectPage(pageQuery.build(), lqw);
        return TableDataInfo.build(toVoList(result.getRecords()), result.getTotal());
    }

    private LambdaQueryWrapper<AdsUserControl> buildQueryWrapper(AdsUserControlQueryBo bo) {
        LambdaQueryWrapper<AdsUserControl> lqw = Wrappers.lambdaQuery();
        lqw.eq(StrUtil.isNotBlank(bo.getPackageId()), AdsUserControl::getPackageId, bo.getPackageId());
        lqw.eq(bo.getStatus() != null, AdsUserControl::getStatus, bo.getStatus());
        lqw.orderByDesc(AdsUserControl::getUpdateTime);
        return lqw;
    }

    @Override
    public Boolean insertByBo(AdsUserControlSaveBo bo) {
        AdsUserControl add = toEntity(bo);
        normalize(add);
        validPackage(add);
        boolean ok = baseMapper.insert(add) > 0;
        if (ok) {
            invalidateCache();
        }
        return ok;
    }

    @Override
    public Boolean updateByBo(AdsUserControlEditBo bo) {
        AdsUserControl update = toEntity(bo);
        if (baseMapper.selectById(update.getId()) == null) {
            throw new BaseException("广告用户控制不存在");
        }
        normalize(update);
        validPackage(update);
        boolean ok = baseMapper.updateById(update) > 0;
        if (ok) {
            invalidateCache();
        }
        return ok;
    }

    private void normalize(AdsUserControl conf) {
        if (conf.getThreshold() == null || conf.getThreshold() <= 0) {
            conf.setThreshold(DEFAULT_THRESHOLD);
        }
        if (conf.getTestUserIds() == null) {
            conf.setTestUserIds("");
        } else {
            conf.setTestUserIds(conf.getTestUserIds().trim());
        }
        if (conf.getForceUserIds() == null) {
            conf.setForceUserIds("");
        } else {
            conf.setForceUserIds(conf.getForceUserIds().trim());
        }
        conf.setForceUserType(UserTypeEnum.getByType(conf.getForceUserType()));
        if (conf.getDpForceDeviceIds() == null) {
            conf.setDpForceDeviceIds("");
        } else {
            conf.setDpForceDeviceIds(conf.getDpForceDeviceIds().trim());
        }
    }

    private void validPackage(AdsUserControl conf) {
        if (conf == null || StrUtil.isBlank(conf.getPackageId())) {
            return;
        }
        String packageId = conf.getPackageId().trim();
        conf.setPackageId(packageId);
        if (BaseConstant.PACKAGE_ALL.equals(packageId)) {
            throw new BaseException("不支持通用分包（ALL）配置");
        }
        LambdaQueryWrapper<AdsUserControl> lqw = Wrappers.lambdaQuery();
        lqw.eq(AdsUserControl::getPackageId, packageId);
        lqw.ne(conf.getId() != null, AdsUserControl::getId, conf.getId());
        if (baseMapper.exists(lqw)) {
            throw new BaseException("该包已存在广告用户控制（一包一条）");
        }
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
    public AdsRedisMarkVo queryRedisMark(Long id) {
        AdsUserControl conf = requireConf(id);
        String packageName = resolvePackageName(conf.getPackageId());
        AdsRedisMarkVo vo = new AdsRedisMarkVo();
        vo.setId(conf.getId());
        vo.setPackageId(conf.getPackageId());
        vo.setPackageName(packageName);
        vo.setPackageSize(adsMarkRedisHelper.packageSize(packageName));
        List<AdsRedisMarkVo.VersionItem> versions = new ArrayList<>();
        for (AdsMarkRedisHelper.VersionMark mark : adsMarkRedisHelper.listPackageVersionMarks(packageName)) {
            AdsRedisMarkVo.VersionItem item = new AdsRedisMarkVo.VersionItem();
            item.setAppVersion(mark.appVersion());
            item.setSize(mark.size());
            versions.add(item);
        }
        vo.setVersions(versions);
        return vo;
    }

    @Override
    public void clearRedisPackageMark(Long id) {
        AdsUserControl conf = requireConf(id);
        String packageName = resolvePackageName(conf.getPackageId());
        adsMarkRedisHelper.clearPackage(packageName);
        log.info("[ads-user-control] clear package mark id={} packageId={} packageName={}",
            id, conf.getPackageId(), packageName);
    }

    @Override
    public void clearRedisPackageVersionMark(Long id, String appVersion) {
        if (StrUtil.isBlank(appVersion)) {
            throw new BaseException("应用版本不能为空");
        }
        AdsUserControl conf = requireConf(id);
        String packageName = resolvePackageName(conf.getPackageId());
        adsMarkRedisHelper.clearPackageVersion(packageName, appVersion.trim());
        log.info("[ads-user-control] clear package-version mark id={} packageId={} packageName={} appVersion={}",
            id, conf.getPackageId(), packageName, appVersion);
    }

    private AdsUserControl requireConf(Long id) {
        AdsUserControl conf = baseMapper.selectById(id);
        if (conf == null) {
            throw new BaseException("广告用户控制不存在");
        }
        return conf;
    }

    private String resolvePackageName(String packageId) {
        if (StrUtil.isBlank(packageId)) {
            throw new BaseException("归属包为空");
        }
        List<PackageConfigVo> list = packageConfigService.querySelect();
        if (list != null) {
            for (PackageConfigVo item : list) {
                if (item != null && packageId.equals(item.getPackageId()) && StrUtil.isNotBlank(item.getPackageName())) {
                    return item.getPackageName().trim();
                }
            }
        }
        throw new BaseException("未找到包名，无法操作 Redis 标记");
    }

    private AdsUserControl toEntity(AdsUserControlSaveBo bo) {
        AdsUserControl conf = new AdsUserControl();
        conf.setPackageId(bo.getPackageId());
        conf.setThreshold(bo.getThreshold());
        conf.setTestUserIds(bo.getTestUserIds());
        conf.setForceUserIds(bo.getForceUserIds());
        conf.setForceUserType(bo.getForceUserType());
        conf.setDpForceDeviceIds(bo.getDpForceDeviceIds());
        conf.setStatus(bo.getStatus());
        return conf;
    }

    private AdsUserControl toEntity(AdsUserControlEditBo bo) {
        AdsUserControl conf = new AdsUserControl();
        conf.setId(bo.getId());
        conf.setPackageId(bo.getPackageId());
        conf.setThreshold(bo.getThreshold());
        conf.setTestUserIds(bo.getTestUserIds());
        conf.setForceUserIds(bo.getForceUserIds());
        conf.setForceUserType(bo.getForceUserType());
        conf.setDpForceDeviceIds(bo.getDpForceDeviceIds());
        conf.setStatus(bo.getStatus());
        return conf;
    }

    private List<AdsUserControlVo> toVoList(List<AdsUserControl> list) {
        if (list == null) {
            return List.of();
        }
        return list.stream().map(this::toVo).collect(Collectors.toList());
    }

    private AdsUserControlVo toVo(AdsUserControl conf) {
        if (conf == null) {
            return null;
        }
        AdsUserControlVo vo = new AdsUserControlVo();
        vo.setId(conf.getId());
        vo.setPackageId(conf.getPackageId());
        vo.setThreshold(conf.getThreshold());
        vo.setTestUserIds(conf.getTestUserIds());
        vo.setForceUserIds(conf.getForceUserIds());
        vo.setForceUserType(conf.getForceUserType());
        vo.setDpForceDeviceIds(conf.getDpForceDeviceIds());
        vo.setStatus(conf.getStatus());
        vo.setUpdateTime(conf.getUpdateTime());
        vo.setCreateTime(conf.getCreateTime());
        return vo;
    }
}
