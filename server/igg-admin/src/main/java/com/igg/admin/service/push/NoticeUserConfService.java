package com.igg.admin.service.push;

import com.igg.admin.domain.bo.push.NoticeUserConfEditBo;
import com.igg.admin.domain.bo.push.NoticeUserConfQueryBo;
import com.igg.admin.domain.bo.push.NoticeUserConfSaveBo;
import com.igg.admin.domain.vo.push.NoticeUserConfVo;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.push.NoticeUserConf;

import java.util.Collection;

/**
 * 推送用户队列配置
 */
public interface NoticeUserConfService {

    NoticeUserConfVo queryById(Long id);

    NoticeUserConf queryJson(Long id);

    TableDataInfo<NoticeUserConfVo> queryPageList(NoticeUserConfQueryBo bo, PageQuery pageQuery);

    Boolean insertByBo(NoticeUserConfSaveBo bo);

    Boolean updateByBo(NoticeUserConfEditBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
