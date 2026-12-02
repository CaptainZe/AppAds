package com.igg.admin.service.base;

import com.igg.admin.domain.bo.base.AppParamsEditBo;
import com.igg.admin.domain.bo.base.AppParamsQueryBo;
import com.igg.admin.domain.bo.base.AppParamsSaveBo;
import com.igg.admin.domain.vo.base.AppParamsVo;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.AppParams;

import java.util.Collection;

public interface AppParamsService {

    AppParamsVo queryById(Long id);

    AppParams queryJson(Long id);

    TableDataInfo<AppParamsVo> queryPageList(AppParamsQueryBo bo, PageQuery pageQuery);

    Boolean insertByBo(AppParamsSaveBo bo);

    Boolean updateByBo(AppParamsEditBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
