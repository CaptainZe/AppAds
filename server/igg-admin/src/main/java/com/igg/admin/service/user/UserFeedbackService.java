package com.igg.admin.service.user;

import com.igg.admin.domain.bo.user.UserFeedbackQueryBo;
import com.igg.admin.domain.vo.user.UserFeedbackVo;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.UserFeedback;

import java.util.List;

/**
 * 用户反馈
 */
public interface UserFeedbackService {

    UserFeedbackVo queryById(Long id);

    UserFeedback queryJson(Long id);

    TableDataInfo<UserFeedbackVo> queryPageList(UserFeedbackQueryBo bo, PageQuery pageQuery);

    List<UserFeedbackVo> queryList(UserFeedbackQueryBo bo);
}
