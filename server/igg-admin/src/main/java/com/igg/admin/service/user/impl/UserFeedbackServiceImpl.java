package com.igg.admin.service.user.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.igg.admin.domain.bo.user.UserFeedbackQueryBo;
import com.igg.admin.domain.vo.user.UserFeedbackVo;
import com.igg.admin.mapper.user.UserFeedbackMapper;
import com.igg.admin.service.base.PackageConfigService;
import com.igg.admin.service.user.UserFeedbackService;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.UserFeedback;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 用户反馈
 */
@RequiredArgsConstructor
@Service
public class UserFeedbackServiceImpl implements UserFeedbackService {

    private final UserFeedbackMapper baseMapper;
    private final PackageConfigService packageConfigService;

    @Override
    public UserFeedbackVo queryById(Long id) {
        UserFeedbackVo vo = baseMapper.selectVoById(id);
        fillPackageName(vo);
        return vo;
    }

    @Override
    public UserFeedback queryJson(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public TableDataInfo<UserFeedbackVo> queryPageList(UserFeedbackQueryBo bo, PageQuery pageQuery) {
        Page<UserFeedbackVo> result = baseMapper.selectVoPage(pageQuery.build(), buildQueryWrapper(bo));
        Map<String, String> map = packageConfigService.queryIdCache();
        result.getRecords().forEach(r -> {
            if (StrUtil.isNotBlank(r.getPackageId())) {
                r.setPackageName(map.get(r.getPackageId()));
            }
        });
        return TableDataInfo.build(result);
    }

    @Override
    public List<UserFeedbackVo> queryList(UserFeedbackQueryBo bo) {
        List<UserFeedbackVo> list = baseMapper.selectVoList(buildQueryWrapper(bo));
        Map<String, String> map = packageConfigService.queryIdCache();
        list.forEach(r -> {
            if (StrUtil.isNotBlank(r.getPackageId())) {
                r.setPackageName(map.get(r.getPackageId()));
            }
        });
        return list;
    }

    private LambdaQueryWrapper<UserFeedback> buildQueryWrapper(UserFeedbackQueryBo bo) {
        LambdaQueryWrapper<UserFeedback> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getUserId() != null, UserFeedback::getUserId, bo.getUserId());
        lqw.eq(StrUtil.isNotBlank(bo.getPackageId()), UserFeedback::getPackageId, bo.getPackageId());
        lqw.eq(bo.getPlatform() != null, UserFeedback::getPlatform, bo.getPlatform());
        lqw.like(StrUtil.isNotBlank(bo.getContent()), UserFeedback::getContent, bo.getContent());
        lqw.orderByDesc(UserFeedback::getCreateTime);
        return lqw;
    }

    private void fillPackageName(UserFeedbackVo vo) {
        if (vo == null || StrUtil.isBlank(vo.getPackageId())) {
            return;
        }
        Map<String, String> map = packageConfigService.queryIdCache();
        vo.setPackageName(map.get(vo.getPackageId()));
    }
}
