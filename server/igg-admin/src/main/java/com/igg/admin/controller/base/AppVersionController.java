package com.igg.admin.controller.base;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.igg.admin.domain.bo.StatusEditBo;
import com.igg.admin.domain.bo.base.AppVersionEditBo;
import com.igg.admin.domain.bo.base.AppVersionQueryBo;
import com.igg.admin.domain.bo.base.AppVersionSaveBo;
import com.igg.admin.domain.vo.base.AppVersionVo;
import com.igg.admin.service.base.AppVersionService;
import com.igg.common.core.domain.R;
import com.igg.common.core.validate.AddGroup;
import com.igg.common.core.validate.EditGroup;
import com.igg.excel.utils.ExcelUtil;
import com.igg.idempotent.annotation.RepeatSubmit;
import com.igg.log.annotation.Log;
import com.igg.log.enums.BusinessType;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.AppVersion;
import com.igg.web.core.BaseController;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * App 版本管理
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/appVersion")
public class AppVersionController extends BaseController {

    private final AppVersionService appVersionService;

    @SaCheckPermission("business:appVersion:list")
    @GetMapping("/list")
    public TableDataInfo<AppVersionVo> list(AppVersionQueryBo bo, PageQuery pageQuery) {
        return appVersionService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("business:appVersion:export")
    @Log(title = "App版本管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(AppVersionQueryBo bo, HttpServletResponse response) {
        List<AppVersionVo> list = appVersionService.queryList(bo);
        ExcelUtil.exportExcel(list, "App版本管理", AppVersionVo.class, response);
    }

    @SaCheckPermission("business:appVersion:query")
    @GetMapping("/{id}")
    public R<AppVersionVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(appVersionService.queryById(id));
    }

    @SaCheckPermission("business:appVersion:query")
    @GetMapping("/json/{id}")
    public R<AppVersion> getJson(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(appVersionService.queryJson(id));
    }

    @SaCheckPermission("business:appVersion:add")
    @Log(title = "App版本管理", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody AppVersionSaveBo bo) {
        return toAjax(appVersionService.insertByBo(bo));
    }

    @SaCheckPermission("business:appVersion:edit")
    @Log(title = "App版本管理", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody AppVersionEditBo bo) {
        return toAjax(appVersionService.updateByBo(bo));
    }

    @SaCheckPermission("business:appVersion:edit")
    @Log(title = "App版本管理", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping("/status")
    public R<Void> editStatus(@Validated @RequestBody StatusEditBo bo) {
        return toAjax(appVersionService.updateStatusByBo(bo));
    }

    @SaCheckPermission("business:appVersion:remove")
    @Log(title = "App版本管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ids) {
        return toAjax(appVersionService.deleteWithValidByIds(List.of(ids), true));
    }
}
