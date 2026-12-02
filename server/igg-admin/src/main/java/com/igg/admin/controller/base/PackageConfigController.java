package com.igg.admin.controller.base;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.igg.admin.domain.bo.base.PackageConfigEditBo;
import com.igg.admin.domain.bo.base.PackageConfigQueryBo;
import com.igg.admin.domain.bo.base.PackageConfigSaveBo;
import com.igg.admin.domain.vo.base.PackageConfigKeyVo;
import com.igg.admin.domain.vo.base.PackageConfigVo;
import com.igg.admin.service.base.PackageConfigService;
import com.igg.common.core.domain.R;
import com.igg.excel.utils.ExcelUtil;
import com.igg.idempotent.annotation.RepeatSubmit;
import com.igg.log.annotation.Log;
import com.igg.log.enums.BusinessType;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.PackageConfig;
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

@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/packageConfig")
public class PackageConfigController extends BaseController {

    private final PackageConfigService packageConfigService;

    @SaCheckPermission("business:packageConfig:list")
    @GetMapping("/list")
    public TableDataInfo<PackageConfigVo> list(PackageConfigQueryBo bo, PageQuery pageQuery) {
        return packageConfigService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("business:packageConfig:list")
    @GetMapping("/selectWithAll")
    public R<List<PackageConfigVo>> selectWithAll() {
        return R.ok(packageConfigService.querySelectWithAll());
    }

    @SaCheckPermission("business:packageConfig:list")
    @GetMapping("/select")
    public R<List<PackageConfigVo>> select() {
        return R.ok(packageConfigService.querySelect());
    }

    @SaCheckPermission("business:packageConfig:export")
    @Log(title = "packageConfig", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(PackageConfigQueryBo bo, HttpServletResponse response) {
        List<PackageConfigVo> list = packageConfigService.queryList(bo);
        ExcelUtil.exportExcel(list, "packageConfig", PackageConfigVo.class, response);
    }

    @SaCheckPermission("business:packageConfig:query")
    @GetMapping("/{id}")
    public R<PackageConfigVo> getInfo(@NotNull(message = "id required") @PathVariable Long id) {
        return R.ok(packageConfigService.queryById(id));
    }

    @SaCheckPermission("business:packageConfig:query")
    @GetMapping("/json/{id}")
    public R<PackageConfig> getJson(@NotNull(message = "id required") @PathVariable Long id) {
        return R.ok(packageConfigService.queryJson(id));
    }

    @SaCheckPermission("business:packageConfig:add")
    @GetMapping("/key")
    public R<PackageConfigKeyVo> key() {
        return R.ok(new PackageConfigKeyVo());
    }

    @SaCheckPermission("business:packageConfig:add")
    @Log(title = "packageConfig", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated @RequestBody PackageConfigSaveBo bo) {
        return toAjax(packageConfigService.insertByBo(bo));
    }

    @SaCheckPermission("business:packageConfig:edit")
    @Log(title = "packageConfig", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated @RequestBody PackageConfigEditBo bo) {
        return toAjax(packageConfigService.updateByBo(bo));
    }

    @SaCheckPermission("business:packageConfig:remove")
    @Log(title = "packageConfig", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "ids required") @PathVariable Long[] ids) {
        return toAjax(packageConfigService.deleteWithValidByIds(List.of(ids), true));
    }
}