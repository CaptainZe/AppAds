package com.igg.admin.service.base;

import com.igg.admin.domain.bo.base.PackageConfigEditBo;
import com.igg.admin.domain.bo.base.PackageConfigQueryBo;
import com.igg.admin.domain.bo.base.PackageConfigSaveBo;
import com.igg.admin.domain.vo.base.PackageConfigVo;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.PackageConfig;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface PackageConfigService {
    PackageConfigVo queryById(Long id);

    PackageConfig queryJson(Long id);

    TableDataInfo<PackageConfigVo> queryPageList(PackageConfigQueryBo bo, PageQuery pageQuery);

    List<PackageConfigVo> queryList(PackageConfigQueryBo bo);

    Boolean insertByBo(PackageConfigSaveBo bo);

    Boolean updateByBo(PackageConfigEditBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    List<PackageConfigVo> querySelect();

    Map<String, String> queryNameCache();

    Map<String, String> queryIdCache();

    List<PackageConfigVo> querySelectWithAll();
}