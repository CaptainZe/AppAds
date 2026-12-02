package com.igg.admin.service.push;

import com.igg.admin.domain.bo.push.NoticeConfEditBo;
import com.igg.admin.domain.bo.push.NoticeConfQueryBo;
import com.igg.admin.domain.bo.push.NoticeConfSaveBo;
import com.igg.admin.domain.vo.push.NoticeConfVo;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.push.NoticeConf;

import java.util.Collection;

/**
 * 推送任务
 */
public interface NoticeConfService {

    NoticeConfVo queryById(Long id);

    NoticeConf queryJson(Long id);

    TableDataInfo<NoticeConfVo> queryPageList(NoticeConfQueryBo bo, PageQuery pageQuery);

    Boolean insertByBo(NoticeConfSaveBo bo);

    Boolean updateByBo(NoticeConfEditBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
