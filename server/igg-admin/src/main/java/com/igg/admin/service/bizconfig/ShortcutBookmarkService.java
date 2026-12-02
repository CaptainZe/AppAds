package com.igg.admin.service.bizconfig;

import com.igg.admin.domain.bo.bizconfig.ShortcutBookmarkEditBo;
import com.igg.admin.domain.bo.bizconfig.ShortcutBookmarkQueryBo;
import com.igg.admin.domain.bo.bizconfig.ShortcutBookmarkSaveBo;
import com.igg.admin.domain.vo.bizconfig.ShortcutBookmarkVo;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.bizconfig.ShortcutBookmark;

import java.util.Collection;

public interface ShortcutBookmarkService {

    ShortcutBookmarkVo queryById(Long id);

    ShortcutBookmark queryJson(Long id);

    TableDataInfo<ShortcutBookmarkVo> queryPageList(ShortcutBookmarkQueryBo bo, PageQuery pageQuery);

    Boolean insertByBo(ShortcutBookmarkSaveBo bo);

    Boolean updateByBo(ShortcutBookmarkEditBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
