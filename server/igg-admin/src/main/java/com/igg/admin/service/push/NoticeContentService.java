package com.igg.admin.service.push;

import com.igg.admin.domain.bo.push.NoticeContentEditBo;
import com.igg.admin.domain.bo.push.NoticeContentQueryBo;
import com.igg.admin.domain.bo.push.NoticeContentSaveBo;
import com.igg.admin.domain.vo.push.NoticeContentExcelVo;
import com.igg.admin.domain.vo.push.NoticeContentVo;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.push.NoticeContent;

import java.util.Collection;
import java.util.List;

/**
 * 推送文案
 */
public interface NoticeContentService {

    NoticeContentVo queryById(Long id);

    NoticeContent queryJson(Long id);

    TableDataInfo<NoticeContentVo> queryPageList(NoticeContentQueryBo bo, PageQuery pageQuery);

    Boolean insertByBo(NoticeContentSaveBo bo);

    Boolean updateByBo(NoticeContentEditBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    List<NoticeContentExcelVo> queryExcelVoList(NoticeContentQueryBo bo);

    Boolean insertOrUpdate(NoticeContent entity);
}
