package com.igg.admin.service.bizconfig;

import com.igg.admin.domain.bo.bizconfig.DomainBlacklistEditBo;
import com.igg.admin.domain.bo.bizconfig.DomainBlacklistQueryBo;
import com.igg.admin.domain.bo.bizconfig.DomainBlacklistSaveBo;
import com.igg.admin.domain.vo.bizconfig.DomainBlacklistVo;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.bizconfig.DomainBlacklist;

import java.util.Collection;

public interface DomainBlacklistService {

    DomainBlacklistVo queryById(Long id);

    DomainBlacklist queryJson(Long id);

    TableDataInfo<DomainBlacklistVo> queryPageList(DomainBlacklistQueryBo bo, PageQuery pageQuery);

    Boolean insertByBo(DomainBlacklistSaveBo bo);

    Boolean updateByBo(DomainBlacklistEditBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
