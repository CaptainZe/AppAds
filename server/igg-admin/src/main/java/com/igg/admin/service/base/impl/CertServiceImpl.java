package com.igg.admin.service.base.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.igg.admin.domain.bo.base.CertEditBo;
import com.igg.admin.domain.bo.base.CertQueryBo;
import com.igg.admin.domain.bo.base.CertSaveBo;
import com.igg.admin.domain.vo.base.CertVo;
import com.igg.admin.service.base.CertService;
import com.igg.common.core.exception.base.BaseException;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.Cert;
import com.igg.mybatis.mapper.CertMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 凭证管理 Service 业务层处理
 */
@RequiredArgsConstructor
@Service
public class CertServiceImpl implements CertService {

    private final CertMapper baseMapper;

    @Override
    public CertVo queryById(Long id) {
        return toVo(baseMapper.selectById(id));
    }

    @Override
    public Cert queryJson(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public TableDataInfo<CertVo> queryPageList(CertQueryBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Cert> lqw = buildQueryWrapper(bo);
        Page<Cert> result = baseMapper.selectPage(pageQuery.build(), lqw);
        return TableDataInfo.build(toVoList(result.getRecords()), result.getTotal());
    }

    @Override
    public List<CertVo> querySelect(CertQueryBo bo) {
        LambdaQueryWrapper<Cert> lqw = buildQueryWrapper(bo);
        lqw.select(Cert::getId, Cert::getCertType, Cert::getCertKey);
        return toVoList(baseMapper.selectList(lqw));
    }

    private LambdaQueryWrapper<Cert> buildQueryWrapper(CertQueryBo bo) {
        LambdaQueryWrapper<Cert> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getCertType() != null, Cert::getCertType, bo.getCertType());
        lqw.like(StrUtil.isNotBlank(bo.getCertKey()), Cert::getCertKey, bo.getCertKey());
        lqw.orderByDesc(Cert::getUpdateTime);
        return lqw;
    }

    @Override
    public Boolean insertByBo(CertSaveBo bo) {
        Cert add = toEntity(bo);
        validCertKeyUnique(add);
        add.setVersion(1);
        return baseMapper.insert(add) > 0;
    }

    @Override
    public Boolean updateByBo(CertEditBo bo) {
        Cert update = toEntity(bo);
        Cert current = baseMapper.selectById(update.getId());
        if (current == null) {
            throw new BaseException("凭证不存在");
        }
        validCertKeyUnique(update);
        // 乐观锁：传入当前 version，由 MP 插件自动 +1；勿手动写成 nextVersion
        update.setVersion(current.getVersion());
        return baseMapper.updateById(update) > 0;
    }

    private void validCertKeyUnique(Cert cert) {
        if (cert == null || StrUtil.isBlank(cert.getCertKey())) {
            return;
        }
        LambdaQueryWrapper<Cert> lqw = Wrappers.lambdaQuery();
        lqw.eq(Cert::getCertKey, cert.getCertKey());
        lqw.ne(cert.getId() != null, Cert::getId, cert.getId());
        if (baseMapper.exists(lqw)) {
            throw new BaseException("凭证 key 已存在");
        }
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        return baseMapper.deleteBatchIds(ids) > 0;
    }

    private Cert toEntity(CertSaveBo bo) {
        if (bo == null) {
            return null;
        }
        Cert cert = new Cert();
        cert.setCertType(bo.getCertType());
        cert.setCertKey(bo.getCertKey());
        cert.setCertContent(bo.getCertContent());
        return cert;
    }

    private Cert toEntity(CertEditBo bo) {
        if (bo == null) {
            return null;
        }
        Cert cert = new Cert();
        cert.setId(bo.getId());
        cert.setCertType(bo.getCertType());
        cert.setCertKey(bo.getCertKey());
        cert.setCertContent(bo.getCertContent());
        return cert;
    }

    private List<CertVo> toVoList(List<Cert> list) {
        if (list == null) {
            return List.of();
        }
        return list.stream().map(this::toVo).collect(Collectors.toList());
    }

    private CertVo toVo(Cert cert) {
        if (cert == null) {
            return null;
        }
        CertVo vo = new CertVo();
        vo.setId(cert.getId());
        vo.setCertType(cert.getCertType());
        vo.setCertKey(cert.getCertKey());
        vo.setCertContent(cert.getCertContent());
        vo.setVersion(cert.getVersion());
        vo.setUpdateTime(cert.getUpdateTime());
        vo.setCreateTime(cert.getCreateTime());
        return vo;
    }
}