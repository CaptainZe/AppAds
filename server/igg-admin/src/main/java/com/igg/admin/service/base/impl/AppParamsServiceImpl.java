package com.igg.admin.service.base.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.igg.admin.domain.bo.base.AppParamsEditBo;
import com.igg.admin.domain.bo.base.AppParamsQueryBo;
import com.igg.admin.domain.bo.base.AppParamsSaveBo;
import com.igg.admin.domain.vo.base.AppParamsVo;
import com.igg.admin.mapper.base.AppParamsMapper;
import com.igg.admin.service.base.AppParamsService;
import com.igg.common.core.constant.BaseConstant;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.exception.base.BaseException;
import com.igg.common.core.utils.JsonUtils;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.AppParams;
import com.igg.mybatis.domain.dto.AppParamItem;
import com.igg.redis.utils.RedisUtils;
import com.igg.satoken.utils.LoginHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RequiredArgsConstructor
@Service
public class AppParamsServiceImpl implements AppParamsService {

    private static final TypeReference<List<AppParamItem>> PARAM_LIST_TYPE = new TypeReference<>() {};

    private final AppParamsMapper baseMapper;

    private void invalidateCache(String packageId) {
        if (StrUtil.isNotBlank(packageId)) {
            RedisUtils.deleteObject(String.format(RedisConstant.APP_PARAMS_ITEM, packageId));
        }
    }

    @Override
    public AppParamsVo queryById(Long id) {
        AppParamsVo vo = baseMapper.selectVoById(id);
        fillExtra(vo);
        return vo;
    }

    @Override
    public AppParams queryJson(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public TableDataInfo<AppParamsVo> queryPageList(AppParamsQueryBo bo, PageQuery pageQuery) {
        Page<AppParamsVo> result = baseMapper.selectVoPage(pageQuery.build(), buildQueryWrapper(bo));
        result.getRecords().forEach(this::fillExtra);
        return TableDataInfo.build(result);
    }

    private LambdaQueryWrapper<AppParams> buildQueryWrapper(AppParamsQueryBo bo) {
        LambdaQueryWrapper<AppParams> lqw = Wrappers.lambdaQuery();
        lqw.eq(StrUtil.isNotBlank(bo.getPackageId()), AppParams::getPackageId, bo.getPackageId());
        lqw.orderByDesc(AppParams::getUpdateTime);
        return lqw;
    }

    @Override
    public Boolean insertByBo(AppParamsSaveBo bo) {
        validatePackage(bo.getPackageId(), null);
        String config = normalizeConfig(bo.getParamList());
        AppParams add = new AppParams();
        add.setPackageId(bo.getPackageId());
        add.setConfig(config);
        add.setOperator(safeOperator());
        boolean ok = baseMapper.insert(add) > 0;
        if (ok) {
            invalidateCache(bo.getPackageId());
        }
        return ok;
    }

    @Override
    public Boolean updateByBo(AppParamsEditBo bo) {
        AppParams current = baseMapper.selectById(bo.getId());
        if (current == null) {
            throw new BaseException("记录不存在");
        }
        validatePackage(bo.getPackageId(), bo.getId());
        String config = normalizeConfig(bo.getParamList());
        AppParams update = new AppParams();
        update.setId(bo.getId());
        update.setPackageId(bo.getPackageId());
        update.setConfig(config);
        update.setOperator(safeOperator());
        boolean ok = baseMapper.updateById(update) > 0;
        if (ok) {
            invalidateCache(current.getPackageId());
            if (!StrUtil.equals(current.getPackageId(), bo.getPackageId())) {
                invalidateCache(bo.getPackageId());
            }
        }
        return ok;
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        List<AppParams> list = baseMapper.selectBatchIds(ids);
        boolean ok = baseMapper.deleteBatchIds(ids) > 0;
        if (ok && CollUtil.isNotEmpty(list)) {
            for (AppParams item : list) {
                invalidateCache(item.getPackageId());
            }
        }
        return ok;
    }

    private void validatePackage(String packageId, Long excludeId) {
        if (BaseConstant.PACKAGE_ALL.equals(packageId)) {
            throw new BaseException("不支持通用分包配置");
        }
        LambdaQueryWrapper<AppParams> lqw = Wrappers.lambdaQuery();
        lqw.eq(AppParams::getPackageId, packageId);
        lqw.ne(excludeId != null, AppParams::getId, excludeId);
        if (baseMapper.exists(lqw)) {
            throw new BaseException("该分包已配置，不允许重复");
        }
    }

    private String normalizeConfig(List<AppParamItem> paramList) {
        if (CollUtil.isEmpty(paramList)) {
            throw new BaseException("请至少配置一项参数");
        }
        List<AppParamItem> normalized = new ArrayList<>();
        Set<String> keys = new HashSet<>();
        for (AppParamItem item : paramList) {
            if (item == null || StrUtil.isBlank(item.getKey())) {
                continue;
            }
            String key = item.getKey().trim();
            if (!keys.add(key)) {
                throw new BaseException("参数key重复: " + key);
            }
            AppParamItem n = new AppParamItem();
            n.setKey(key);
            n.setValue(StrUtil.nullToEmpty(item.getValue()));
            n.setRemark(StrUtil.nullToEmpty(item.getRemark()));
            normalized.add(n);
        }
        if (normalized.isEmpty()) {
            throw new BaseException("请至少配置一项有效参数");
        }
        return JsonUtils.toJsonString(normalized);
    }

    private void fillExtra(AppParamsVo vo) {
        if (vo == null) {
            return;
        }
        List<AppParamItem> list = parseConfig(vo.getConfig());
        vo.setParamList(list);
        vo.setKeyCount(list.size());
    }

    private List<AppParamItem> parseConfig(String config) {
        if (StrUtil.isBlank(config)) {
            return List.of();
        }
        List<AppParamItem> list = JsonUtils.parseObject(config, PARAM_LIST_TYPE);
        return list == null ? List.of() : list;
    }

    private String safeOperator() {
        try {
            return StrUtil.blankToDefault(LoginHelper.getUsername(), "");
        } catch (Exception e) {
            return "";
        }
    }
}
