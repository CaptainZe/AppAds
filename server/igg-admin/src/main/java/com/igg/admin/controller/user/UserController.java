package com.igg.admin.controller.user;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.igg.admin.domain.bo.user.UserEditBo;
import com.igg.admin.domain.bo.user.UserQueryBo;
import com.igg.admin.domain.vo.user.UserEsVo;
import com.igg.admin.service.user.UserService;
import com.igg.common.core.domain.R;
import com.igg.idempotent.annotation.RepeatSubmit;
import com.igg.log.annotation.Log;
import com.igg.log.enums.BusinessType;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.web.core.BaseController;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/bizUser/user")
public class UserController extends BaseController {

    private final UserService userService;

    @SaCheckPermission("bizUser:user:list")
    @GetMapping("/list")
    public TableDataInfo<UserEsVo> list(UserQueryBo bo, PageQuery pageQuery) {
        return userService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("bizUser:user:query")
    @GetMapping("/{id}")
    public R<UserEsVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable String id) {
        return R.ok(userService.queryById(id));
    }

    @SaCheckPermission("bizUser:user:query")
    @GetMapping("/json/{id}")
    public R<UserEsVo> getJson(@NotNull(message = "主键不能为空") @PathVariable String id) {
        return R.ok(userService.queryById(id));
    }

    @SaCheckPermission("bizUser:user:edit")
    @Log(title = "用户", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated @RequestBody UserEditBo bo) {
        return toAjax(userService.updateByBo(bo));
    }
}
