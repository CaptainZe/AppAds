package com.igg.api.controller.user;

import com.igg.api.domain.bo.user.UserFeedbackBo;
import com.igg.api.domain.bo.user.UserSearchHistoryReportBo;
import com.igg.api.domain.bo.user.UserShortcutBookmarkReportBo;
import com.igg.api.domain.vo.ResultVo;
import com.igg.api.domain.vo.user.UserSearchHistoryVo;
import com.igg.api.domain.vo.user.UserShortcutBookmarkVo;
import com.igg.api.service.bizconfig.UserBizHistoryService;
import com.igg.api.service.user.UserFeedbackService;
import com.igg.common.core.domain.R;
import com.igg.common.core.helper.LoginApiHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户接口
 */
@Tag(name = "用户相关接口")
@Slf4j
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserFeedbackService userFeedbackService;
    private final UserBizHistoryService userBizHistoryService;

    @Operation(summary = "用户反馈")
    @PostMapping("/userFeedback")
    public R<ResultVo<Boolean>> userFeedback(@Validated @RequestBody UserFeedbackBo bo) {
        return R.data(userFeedbackService.saveFeedback(bo));
    }

    @Operation(summary = "上报用户搜索历史")
    @PostMapping("/userSearchHistory/report")
    public R<ResultVo<Boolean>> reportUserSearchHistory(@Validated @RequestBody UserSearchHistoryReportBo bo) {
        userBizHistoryService.reportSearchHistory(LoginApiHelper.getUserId(), bo);
        return R.data(ResultVo.data(true));
    }

    @Operation(summary = "获取用户搜索历史")
    @PostMapping("/userSearchHistory/get")
    public R<UserSearchHistoryVo> getUserSearchHistory() {
        UserSearchHistoryVo vo = new UserSearchHistoryVo();
        vo.setList(userBizHistoryService.getSearchHistory(LoginApiHelper.getUserId()));
        return R.data(vo);
    }

    @Operation(summary = "上报用户快捷书签")
    @PostMapping("/userShortcutBookmark/report")
    public R<ResultVo<Boolean>> reportUserShortcutBookmark(@Validated @RequestBody UserShortcutBookmarkReportBo bo) {
        userBizHistoryService.reportShortcutBookmark(LoginApiHelper.getUserId(), bo);
        return R.data(ResultVo.data(true));
    }

    @Operation(summary = "获取用户快捷书签")
    @PostMapping("/userShortcutBookmark/get")
    public R<UserShortcutBookmarkVo> getUserShortcutBookmark() {
        UserShortcutBookmarkVo vo = new UserShortcutBookmarkVo();
        vo.setList(userBizHistoryService.getShortcutBookmark(LoginApiHelper.getUserId()));
        return R.data(vo);
    }
}
