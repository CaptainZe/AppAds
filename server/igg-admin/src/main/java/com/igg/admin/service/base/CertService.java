package com.igg.admin.service.base;

import com.igg.admin.domain.bo.base.CertEditBo;
import com.igg.admin.domain.bo.base.CertQueryBo;
import com.igg.admin.domain.bo.base.CertSaveBo;
import com.igg.admin.domain.vo.base.CertVo;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.Cert;

import java.util.Collection;
import java.util.List;

/**
 * 凭证管理 Service 接口
 */
public interface CertService {

    CertVo queryById(Long id);

    Cert queryJson(Long id);

    TableDataInfo<CertVo> queryPageList(CertQueryBo bo, PageQuery pageQuery);

    List<CertVo> querySelect(CertQueryBo bo);

    Boolean insertByBo(CertSaveBo bo);

    Boolean updateByBo(CertEditBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}