package com.igg.admin.service.ads;

import com.igg.admin.domain.bo.ads.AdsUserControlEditBo;
import com.igg.admin.domain.bo.ads.AdsUserControlQueryBo;
import com.igg.admin.domain.bo.ads.AdsUserControlSaveBo;
import com.igg.admin.domain.vo.ads.AdsRedisMarkVo;
import com.igg.admin.domain.vo.ads.AdsUserControlVo;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.ads.AdsUserControl;

import java.util.Collection;

/**
 * 广告用户控制
 */
public interface AdsUserControlService {

    AdsUserControlVo queryById(Long id);

    AdsUserControl queryJson(Long id);

    TableDataInfo<AdsUserControlVo> queryPageList(AdsUserControlQueryBo bo, PageQuery pageQuery);

    Boolean insertByBo(AdsUserControlSaveBo bo);

    Boolean updateByBo(AdsUserControlEditBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    AdsRedisMarkVo queryRedisMark(Long id);

    void clearRedisPackageMark(Long id);

    void clearRedisPackageVersionMark(Long id, String appVersion);
}
