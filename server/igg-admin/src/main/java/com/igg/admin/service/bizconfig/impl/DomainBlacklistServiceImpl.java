package com.igg.admin.service.bizconfig.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.igg.admin.domain.bo.bizconfig.DomainBlacklistEditBo;
import com.igg.admin.domain.bo.bizconfig.DomainBlacklistQueryBo;
import com.igg.admin.domain.bo.bizconfig.DomainBlacklistSaveBo;
import com.igg.admin.domain.vo.bizconfig.DomainBlacklistVo;
import com.igg.admin.service.bizconfig.DomainBlacklistService;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.exception.base.BaseException;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.bizconfig.DomainBlacklist;
import com.igg.mybatis.mapper.bizconfig.DomainBlacklistMapper;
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
public class DomainBlacklistServiceImpl implements DomainBlacklistService {

    private final DomainBlacklistMapper baseMapper;

    private void invalidateCache() {
        RedisUtils.deleteObject(RedisConstant.DOMAIN_BLACKLIST_LIST);
        log.info("[domain-blacklist] 刷新缓存");
    }

    @Override
    public DomainBlacklistVo queryById(Long id) {
        return toVo(baseMapper.selectById(id));
    }

    @Override
    public DomainBlacklist queryJson(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public TableDataInfo<DomainBlacklistVo> queryPageList(DomainBlacklistQueryBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<DomainBlacklist> lqw = buildQueryWrapper(bo);
        Page<DomainBlacklist> result = baseMapper.selectPage(pageQuery.build(), lqw);
        return TableDataInfo.build(toVoList(result.getRecords()), result.getTotal());
    }

    private LambdaQueryWrapper<DomainBlacklist> buildQueryWrapper(DomainBlacklistQueryBo bo) {
        LambdaQueryWrapper<DomainBlacklist> lqw = Wrappers.lambdaQuery();
        lqw.like(StrUtil.isNotBlank(bo.getDomain()), DomainBlacklist::getDomain, bo.getDomain());
        lqw.like(StrUtil.isNotBlank(bo.getName()), DomainBlacklist::getName, bo.getName());
        lqw.orderByDesc(DomainBlacklist::getUpdateTime);
        return lqw;
    }

    @Override
    public Boolean insertByBo(DomainBlacklistSaveBo bo) {
        DomainBlacklist add = toEntity(bo);
        normalize(add);
        boolean ok = baseMapper.insert(add) > 0;
        if (ok) {
            invalidateCache();
        }
        return ok;
    }

    @Override
    public Boolean updateByBo(DomainBlacklistEditBo bo) {
        DomainBlacklist update = toEntity(bo);
        if (baseMapper.selectById(update.getId()) == null) {
            throw new BaseException("域名黑名单不存在");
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

    private void normalize(DomainBlacklist entity) {
        if (entity.getName() == null) {
            entity.setName("");
        }
        if (entity.getDomain() != null) {
            entity.setDomain(entity.getDomain().trim());
        }
    }

    private DomainBlacklist toEntity(DomainBlacklistSaveBo bo) {
        DomainBlacklist entity = new DomainBlacklist();
        entity.setDomain(bo.getDomain());
        entity.setName(bo.getName());
        return entity;
    }

    private DomainBlacklist toEntity(DomainBlacklistEditBo bo) {
        DomainBlacklist entity = new DomainBlacklist();
        entity.setId(bo.getId());
        entity.setDomain(bo.getDomain());
        entity.setName(bo.getName());
        return entity;
    }

    private List<DomainBlacklistVo> toVoList(List<DomainBlacklist> list) {
        if (list == null) {
            return List.of();
        }
        return list.stream().map(this::toVo).collect(Collectors.toList());
    }

    private DomainBlacklistVo toVo(DomainBlacklist entity) {
        if (entity == null) {
            return null;
        }
        DomainBlacklistVo vo = new DomainBlacklistVo();
        vo.setId(entity.getId());
        vo.setDomain(entity.getDomain());
        vo.setName(entity.getName());
        vo.setUpdateTime(entity.getUpdateTime());
        vo.setCreateTime(entity.getCreateTime());
        return vo;
    }
}
