package com.igg.admin.service.base;

import com.igg.admin.domain.bo.base.AppCopyEditBo;
import com.igg.admin.domain.bo.base.AppCopyQueryBo;
import com.igg.admin.domain.bo.base.AppCopySaveBo;
import com.igg.admin.domain.vo.base.AppCopyExcelVo;
import com.igg.admin.domain.vo.base.AppCopyVo;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.AppCopy;

import java.util.Collection;
import java.util.List;

/**
 * APP 文案管理 Service
 */
public interface AppCopyService {

    AppCopyVo queryById(Long id);

    AppCopy queryJson(Long id);

    TableDataInfo<AppCopyVo> queryPageList(AppCopyQueryBo bo, PageQuery pageQuery);

    Boolean insertByBo(AppCopySaveBo bo);

    Boolean updateByBo(AppCopyEditBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    AppCopy queryByTextKey(String textKey);

    void insertOrUpdate(AppCopy appCopy);

    void refreshCache();

    List<AppCopyExcelVo> queryExcelVoList(AppCopyQueryBo bo);
}
