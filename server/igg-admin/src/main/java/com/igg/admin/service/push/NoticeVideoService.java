package com.igg.admin.service.push;

import com.igg.admin.domain.bo.push.NoticeVideoEditBo;
import com.igg.admin.domain.bo.push.NoticeVideoQueryBo;
import com.igg.admin.domain.bo.push.NoticeVideoSaveBo;
import com.igg.admin.domain.vo.push.NoticeVideoExcelVo;
import com.igg.admin.domain.vo.push.NoticeVideoVo;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.push.NoticeVideo;

import java.util.Collection;
import java.util.List;

/**
 * 推送视频（admin）
 */
public interface NoticeVideoService {

    NoticeVideoVo queryById(Long id);

    NoticeVideo queryJson(Long id);

    TableDataInfo<NoticeVideoVo> queryPageList(NoticeVideoQueryBo bo, PageQuery pageQuery);

    Boolean insertByBo(NoticeVideoSaveBo bo);

    Boolean updateByBo(NoticeVideoEditBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    List<NoticeVideoExcelVo> queryExcelVoList(NoticeVideoQueryBo bo);

    Boolean insertOrUpdate(NoticeVideo entity);

    /** 异步封面压缩（不转存外链）；assignId 为空则扫表 */
    void compressImageAsync(Long assignId);
}
