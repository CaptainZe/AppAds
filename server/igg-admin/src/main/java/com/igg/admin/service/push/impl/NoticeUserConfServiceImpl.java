package com.igg.admin.service.push.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.igg.admin.domain.bo.push.NoticeUserConfEditBo;
import com.igg.admin.domain.bo.push.NoticeUserConfQueryBo;
import com.igg.admin.domain.bo.push.NoticeUserConfSaveBo;
import com.igg.admin.domain.vo.push.NoticeUserConfVo;
import com.igg.admin.service.push.NoticeUserConfService;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.exception.base.BaseException;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.push.NoticeUserConf;
import com.igg.mybatis.mapper.push.NoticeUserConfMapper;
import com.igg.redis.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 推送用户队列配置
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class NoticeUserConfServiceImpl implements NoticeUserConfService {

    private final NoticeUserConfMapper baseMapper;

    private void invalidateCache() {
        RedisUtils.deleteObject(RedisConstant.NOTICE_USER_CONF_MAP);
        log.info("[notice-user-conf] 刷新缓存");
    }

    @Override
    public NoticeUserConfVo queryById(Long id) {
        return toVo(baseMapper.selectById(id));
    }

    @Override
    public NoticeUserConf queryJson(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public TableDataInfo<NoticeUserConfVo> queryPageList(NoticeUserConfQueryBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<NoticeUserConf> lqw = buildQueryWrapper(bo);
        Page<NoticeUserConf> result = baseMapper.selectPage(pageQuery.build(), lqw);
        return TableDataInfo.build(toVoList(result.getRecords()), result.getTotal());
    }

    private LambdaQueryWrapper<NoticeUserConf> buildQueryWrapper(NoticeUserConfQueryBo bo) {
        LambdaQueryWrapper<NoticeUserConf> lqw = Wrappers.lambdaQuery();
        lqw.eq(StrUtil.isNotBlank(bo.getPackageId()), NoticeUserConf::getPackageId, bo.getPackageId());
        lqw.eq(bo.getStatus() != null, NoticeUserConf::getStatus, bo.getStatus());
        lqw.orderByDesc(NoticeUserConf::getUpdateTime);
        return lqw;
    }

    @Override
    public Boolean insertByBo(NoticeUserConfSaveBo bo) {
        NoticeUserConf add = toEntity(bo);
        normalize(add);
        validPackageUnique(add);
        boolean ok = baseMapper.insert(add) > 0;
        if (ok) {
            invalidateCache();
        }
        return ok;
    }

    @Override
    public Boolean updateByBo(NoticeUserConfEditBo bo) {
        NoticeUserConf update = toEntity(bo);
        if (baseMapper.selectById(update.getId()) == null) {
            throw new BaseException("用户队列配置不存在");
        }
        normalize(update);
        validPackageUnique(update);
        boolean ok = baseMapper.updateById(update) > 0;
        if (ok) {
            invalidateCache();
        }
        return ok;
    }

    private void normalize(NoticeUserConf conf) {
        if (conf.getMinVersion() == null) {
            conf.setMinVersion(0L);
        }
        if (conf.getActiveDays() == null) {
            conf.setActiveDays(0);
        }
    }

    private void validPackageUnique(NoticeUserConf conf) {
        if (conf == null || StrUtil.isBlank(conf.getPackageId())) {
            return;
        }
        LambdaQueryWrapper<NoticeUserConf> lqw = Wrappers.lambdaQuery();
        lqw.eq(NoticeUserConf::getPackageId, conf.getPackageId());
        lqw.ne(conf.getId() != null, NoticeUserConf::getId, conf.getId());
        if (baseMapper.exists(lqw)) {
            throw new BaseException("该包已存在用户队列配置（一包一条）");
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

    private NoticeUserConf toEntity(NoticeUserConfSaveBo bo) {
        NoticeUserConf conf = new NoticeUserConf();
        conf.setPackageId(bo.getPackageId());
        conf.setMinVersion(bo.getMinVersion());
        conf.setActiveDays(bo.getActiveDays());
        conf.setStatus(bo.getStatus());
        return conf;
    }

    private NoticeUserConf toEntity(NoticeUserConfEditBo bo) {
        NoticeUserConf conf = new NoticeUserConf();
        conf.setId(bo.getId());
        conf.setPackageId(bo.getPackageId());
        conf.setMinVersion(bo.getMinVersion());
        conf.setActiveDays(bo.getActiveDays());
        conf.setStatus(bo.getStatus());
        return conf;
    }

    private List<NoticeUserConfVo> toVoList(List<NoticeUserConf> list) {
        if (list == null) {
            return List.of();
        }
        return list.stream().map(this::toVo).collect(Collectors.toList());
    }

    private NoticeUserConfVo toVo(NoticeUserConf conf) {
        if (conf == null) {
            return null;
        }
        NoticeUserConfVo vo = new NoticeUserConfVo();
        vo.setId(conf.getId());
        vo.setPackageId(conf.getPackageId());
        vo.setMinVersion(conf.getMinVersion());
        vo.setActiveDays(conf.getActiveDays());
        vo.setStatus(conf.getStatus());
        vo.setUpdateTime(conf.getUpdateTime());
        vo.setCreateTime(conf.getCreateTime());
        return vo;
    }
}
