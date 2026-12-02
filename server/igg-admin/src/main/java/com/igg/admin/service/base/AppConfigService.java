package com.igg.admin.service.base;

import com.igg.admin.domain.bo.base.AppConfigEditBo;
import com.igg.admin.domain.bo.base.AppConfigQueryBo;
import com.igg.admin.domain.bo.base.AppConfigSaveBo;
import com.igg.admin.domain.vo.base.AppConfigVo;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.AppConfig;

import java.util.Collection;
import java.util.List;

/**
 * APP 参数配置管理 Service
 */
public interface AppConfigService {

    AppConfigVo queryById(Long id);

    AppConfig queryJson(Long id);

    AppConfig queryByPackageAndKey(String packageId, String configKey);

    TableDataInfo<AppConfigVo> queryPageList(AppConfigQueryBo bo, PageQuery pageQuery);

    List<AppConfigVo> queryList(AppConfigQueryBo bo);

    Boolean insertByBo(AppConfigSaveBo bo);

    Boolean insertOrUpdate(AppConfig appConfig);

    Boolean updateByBo(AppConfigEditBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
