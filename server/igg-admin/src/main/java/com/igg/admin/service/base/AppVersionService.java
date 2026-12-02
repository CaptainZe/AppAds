package com.igg.admin.service.base;

import com.igg.admin.domain.bo.StatusEditBo;
import com.igg.admin.domain.bo.base.AppVersionEditBo;
import com.igg.admin.domain.bo.base.AppVersionQueryBo;
import com.igg.admin.domain.bo.base.AppVersionSaveBo;
import com.igg.admin.domain.vo.base.AppVersionVo;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.AppVersion;

import java.util.Collection;
import java.util.List;

/**
 * App 版本管理 Service
 */
public interface AppVersionService {

    AppVersionVo queryById(Long id);

    AppVersion queryJson(Long id);

    TableDataInfo<AppVersionVo> queryPageList(AppVersionQueryBo bo, PageQuery pageQuery);

    List<AppVersionVo> queryList(AppVersionQueryBo bo);

    Boolean insertByBo(AppVersionSaveBo bo);

    Boolean updateByBo(AppVersionEditBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    Boolean updateStatusByBo(StatusEditBo bo);
}
