package com.igg.admin.service.bizconfig.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.igg.admin.domain.bo.bizconfig.ShortcutBookmarkEditBo;
import com.igg.admin.domain.bo.bizconfig.ShortcutBookmarkQueryBo;
import com.igg.admin.domain.bo.bizconfig.ShortcutBookmarkSaveBo;
import com.igg.admin.domain.vo.bizconfig.ShortcutBookmarkVo;
import com.igg.admin.service.bizconfig.ShortcutBookmarkService;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.exception.base.BaseException;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.bizconfig.ShortcutBookmark;
import com.igg.mybatis.mapper.bizconfig.ShortcutBookmarkMapper;
import com.igg.redis.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
@Service
public class ShortcutBookmarkServiceImpl implements ShortcutBookmarkService {

    private final ShortcutBookmarkMapper baseMapper;

    private void invalidateCache() {
        RedisUtils.deleteObject(RedisConstant.SHORTCUT_BOOKMARK_MAP);
        log.info("[shortcut-bookmark] 刷新缓存");
    }

    @Override
    public ShortcutBookmarkVo queryById(Long id) {
        return toVo(baseMapper.selectById(id));
    }

    @Override
    public ShortcutBookmark queryJson(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public TableDataInfo<ShortcutBookmarkVo> queryPageList(ShortcutBookmarkQueryBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<ShortcutBookmark> lqw = buildQueryWrapper(bo);
        Page<ShortcutBookmark> result = baseMapper.selectPage(pageQuery.build(), lqw);
        return TableDataInfo.build(toVoList(result.getRecords()), result.getTotal());
    }

    private LambdaQueryWrapper<ShortcutBookmark> buildQueryWrapper(ShortcutBookmarkQueryBo bo) {
        LambdaQueryWrapper<ShortcutBookmark> lqw = Wrappers.lambdaQuery();
        lqw.eq(StrUtil.isNotBlank(bo.getPackageId()), ShortcutBookmark::getPackageId, bo.getPackageId());
        lqw.like(StrUtil.isNotBlank(bo.getName()), ShortcutBookmark::getName, bo.getName());
        lqw.eq(bo.getStatus() != null, ShortcutBookmark::getStatus, bo.getStatus());
        lqw.orderByAsc(ShortcutBookmark::getOrderNum);
        lqw.orderByDesc(ShortcutBookmark::getUpdateTime);
        return lqw;
    }

    @Override
    public Boolean insertByBo(ShortcutBookmarkSaveBo bo) {
        ShortcutBookmark add = toEntity(bo);
        normalize(add);
        boolean ok = baseMapper.insert(add) > 0;
        if (ok) {
            invalidateCache();
        }
        return ok;
    }

    @Override
    public Boolean updateByBo(ShortcutBookmarkEditBo bo) {
        ShortcutBookmark update = toEntity(bo);
        if (baseMapper.selectById(update.getId()) == null) {
            throw new BaseException("快捷书签不存在");
        }
        normalize(update);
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

    private void normalize(ShortcutBookmark entity) {
        if (entity.getIconUrl() == null) {
            entity.setIconUrl("");
        }
        if (entity.getDescription() == null) {
            entity.setDescription("");
        }
        if (entity.getOrderNum() == null) {
            entity.setOrderNum(0);
        }
    }

    private ShortcutBookmark toEntity(ShortcutBookmarkSaveBo bo) {
        ShortcutBookmark entity = new ShortcutBookmark();
        entity.setPackageId(bo.getPackageId());
        entity.setName(bo.getName());
        entity.setIconUrl(bo.getIconUrl());
        entity.setUrl(bo.getUrl());
        entity.setDescription(bo.getDescription());
        entity.setOrderNum(bo.getOrderNum());
        entity.setStatus(bo.getStatus());
        return entity;
    }

    private ShortcutBookmark toEntity(ShortcutBookmarkEditBo bo) {
        ShortcutBookmark entity = new ShortcutBookmark();
        entity.setId(bo.getId());
        entity.setPackageId(bo.getPackageId());
        entity.setName(bo.getName());
        entity.setIconUrl(bo.getIconUrl());
        entity.setUrl(bo.getUrl());
        entity.setDescription(bo.getDescription());
        entity.setOrderNum(bo.getOrderNum());
        entity.setStatus(bo.getStatus());
        return entity;
    }

    private List<ShortcutBookmarkVo> toVoList(List<ShortcutBookmark> list) {
        if (list == null) {
            return List.of();
        }
        return list.stream().map(this::toVo).collect(Collectors.toList());
    }

    private ShortcutBookmarkVo toVo(ShortcutBookmark entity) {
        if (entity == null) {
            return null;
        }
        ShortcutBookmarkVo vo = new ShortcutBookmarkVo();
        vo.setId(entity.getId());
        vo.setPackageId(entity.getPackageId());
        vo.setName(entity.getName());
        vo.setIconUrl(entity.getIconUrl());
        vo.setUrl(entity.getUrl());
        vo.setDescription(entity.getDescription());
        vo.setOrderNum(entity.getOrderNum());
        vo.setStatus(entity.getStatus());
        vo.setUpdateTime(entity.getUpdateTime());
        vo.setCreateTime(entity.getCreateTime());
        return vo;
    }
}
