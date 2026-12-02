package com.igg.admin.controller.user;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.igg.admin.domain.bo.user.UserFeedbackQueryBo;
import com.igg.admin.domain.vo.user.UserFeedbackVo;
import com.igg.admin.service.user.UserFeedbackService;
import com.igg.common.core.domain.R;
import com.igg.excel.utils.ExcelUtil;
import com.igg.log.annotation.Log;
import com.igg.log.enums.BusinessType;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.UserFeedback;
import com.igg.web.core.BaseController;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户反馈
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/userFeedback")
public class UserFeedbackController extends BaseController {

    private final UserFeedbackService userFeedbackService;

    @SaCheckPermission("business:userFeedback:list")
    @GetMapping("/list")
    public TableDataInfo<UserFeedbackVo> list(UserFeedbackQueryBo bo, PageQuery pageQuery) {
        return userFeedbackService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("business:userFeedback:query")
    @GetMapping("/{id}")
    public R<UserFeedbackVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(userFeedbackService.queryById(id));
    }

    @SaCheckPermission("business:userFeedback:query")
    @GetMapping("/json/{id}")
    public R<UserFeedback> getJson(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(userFeedbackService.queryJson(id));
    }

    @Log(title = "用户反馈", businessType = BusinessType.EXPORT)
    @SaCheckPermission("business:userFeedback:export")
    @PostMapping("/export")
    public void export(UserFeedbackQueryBo bo, HttpServletResponse response) {
        List<UserFeedbackVo> list = userFeedbackService.queryList(bo);
        ExcelUtil.exportExcel(list, "用户反馈", UserFeedbackVo.class, response);
    }
}
