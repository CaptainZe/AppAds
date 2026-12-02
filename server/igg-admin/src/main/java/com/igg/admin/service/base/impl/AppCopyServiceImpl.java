package com.igg.admin.service.base.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.igg.admin.domain.bo.base.AppCopyEditBo;
import com.igg.admin.domain.bo.base.AppCopyQueryBo;
import com.igg.admin.domain.bo.base.AppCopySaveBo;
import com.igg.admin.domain.vo.base.AppCopyExcelVo;
import com.igg.admin.domain.vo.base.AppCopyVo;
import com.igg.admin.mapper.base.AppCopyMapper;
import com.igg.admin.service.base.AppCopyService;
import com.igg.common.core.constant.BaseConstant;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.exception.base.BaseException;
import com.igg.common.core.utils.MapstructUtils;
import com.igg.common.core.utils.ToolUtils;
import com.igg.mybatis.core.domain.BizEntity;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.AppCopy;
import com.igg.redis.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * APP 文案管理 Service（Redis 缓存与 api 共用 APP_COPY_MAP）
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class AppCopyServiceImpl implements AppCopyService {

    private final AppCopyMapper baseMapper;

    private void invalidateCache() {
        RedisUtils.deleteObject(RedisConstant.APP_COPY_MAP);
    }

    @Override
    public AppCopyVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public AppCopy queryJson(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public TableDataInfo<AppCopyVo> queryPageList(AppCopyQueryBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<AppCopy> lqw = buildQueryWrapper(bo);
        Page<AppCopyVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        result.getRecords().forEach(r ->
                r.setTextContent(ToolUtils.getMutiLangText(r.getTextContent(), BaseConstant.APP_LANG_ZH))
        );
        return TableDataInfo.build(result);
    }

    private LambdaQueryWrapper<AppCopy> buildQueryWrapper(AppCopyQueryBo bo) {
        LambdaQueryWrapper<AppCopy> lqw = Wrappers.lambdaQuery();
        lqw.like(StrUtil.isNotBlank(bo.getTextKey()), AppCopy::getTextKey, bo.getTextKey());
        lqw.eq(StrUtil.isNotBlank(bo.getTextContent()), AppCopy::getTextContent, bo.getTextContent());
        lqw.eq(StrUtil.isNotBlank(bo.getDescription()), AppCopy::getDescription, bo.getDescription());
        lqw.eq(Objects.nonNull(bo.getType()), AppCopy::getType, bo.getType());
        lqw.orderByDesc(AppCopy::getCreateTime);
        return lqw;
    }

    @Override
    public Boolean insertByBo(AppCopySaveBo bo) {
        if (baseMapper.exists(Wrappers.<AppCopy>lambdaQuery().eq(AppCopy::getTextKey, bo.getTextKey()))) {
            throw new BaseException(bo.getTextKey() + "已存在");
        }
        AppCopy add = MapstructUtils.convert(bo, AppCopy.class);
        boolean ok = baseMapper.insert(add) > 0;
        if (ok) {
            invalidateCache();
            log.info("[app-copy] 新增 textKey={}", bo.getTextKey());
        }
        return ok;
    }

    @Override
    public Boolean updateByBo(AppCopyEditBo bo) {
        if (baseMapper.exists(Wrappers.<AppCopy>lambdaQuery().ne(BizEntity::getId, bo.getId())
                .eq(AppCopy::getTextKey, bo.getTextKey()))) {
            throw new BaseException(bo.getTextKey() + "已存在");
        }
        AppCopy update = MapstructUtils.convert(bo, AppCopy.class);
        boolean ok = baseMapper.updateById(update) > 0;
        if (ok) {
            invalidateCache();
            log.info("[app-copy] 修改 id={}, textKey={}", bo.getId(), bo.getTextKey());
        }
        return ok;
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        boolean ok = baseMapper.deleteBatchIds(ids) > 0;
        if (ok) {
            invalidateCache();
            log.info("[app-copy] 删除 ids={}", ids);
        }
        return ok;
    }

    @Override
    public AppCopy queryByTextKey(String textKey) {
        if (StrUtil.isBlank(textKey)) {
            return null;
        }
        return baseMapper.selectOne(Wrappers.<AppCopy>lambdaQuery()
                .eq(AppCopy::getTextKey, textKey)
                .last("LIMIT 1"));
    }

    @Override
    public void insertOrUpdate(AppCopy appCopy) {
        if (appCopy.getId() == null && StrUtil.isNotBlank(appCopy.getTextKey())) {
            AppCopy exist = queryByTextKey(appCopy.getTextKey());
            if (exist != null) {
                appCopy.setId(exist.getId());
            }
        }
        if (appCopy.getId() == null) {
            baseMapper.insert(appCopy);
        } else {
            baseMapper.updateById(appCopy);
        }
        invalidateCache();
    }

    @Override
    public void refreshCache() {
        invalidateCache();
        log.info("[app-copy] 刷新");
    }

    @Override
    public List<AppCopyExcelVo> queryExcelVoList(AppCopyQueryBo bo) {
        LambdaQueryWrapper<AppCopy> lqw = buildQueryWrapper(bo);
        List<AppCopy> appCopies = baseMapper.selectList(lqw);
        return appCopies.stream()
                .map(item -> {
                    AppCopyExcelVo convert = MapstructUtils.convert(item, AppCopyExcelVo.class);
                    convert.setMultiField(item.getTextContent());
                    return convert;
                })
                .toList();
    }
}
