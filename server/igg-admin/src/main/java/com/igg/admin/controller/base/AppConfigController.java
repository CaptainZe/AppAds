package com.igg.admin.controller.base;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.igg.admin.domain.bo.base.AppConfigEditBo;
import com.igg.admin.domain.bo.base.AppConfigQueryBo;
import com.igg.admin.domain.bo.base.AppConfigSaveBo;
import com.igg.admin.domain.vo.base.AppConfigVo;
import com.igg.admin.listener.AppConfigImportListener;
import com.igg.admin.service.base.AppConfigService;
import com.igg.common.core.domain.R;
import com.igg.common.core.validate.AddGroup;
import com.igg.common.core.validate.EditGroup;
import com.igg.excel.core.ExcelResult;
import com.igg.excel.utils.ExcelUtil;
import com.igg.idempotent.annotation.RepeatSubmit;
import com.igg.log.annotation.Log;
import com.igg.log.enums.BusinessType;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.AppConfig;
import com.igg.web.core.BaseController;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * APP 参数配置管理
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/admin/appConfig")
public class AppConfigController extends BaseController {

    private final AppConfigService appConfigService;

    @SaCheckPermission("business:appConfig:list")
    @GetMapping("/list")
    public TableDataInfo<AppConfigVo> list(AppConfigQueryBo bo, PageQuery pageQuery) {
        return appConfigService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("business:appConfig:export")
    @Log(title = "APP参数配置管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(AppConfigQueryBo bo, HttpServletResponse response) {
        List<AppConfigVo> list = appConfigService.queryList(bo);
        ExcelUtil.exportExcel(list, "APP参数配置管理", AppConfigVo.class, response);
    }

    @SaCheckPermission("business:appConfig:import")
    @Log(title = "APP参数配置管理", businessType = BusinessType.IMPORT)
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<Void> importData(@RequestPart("file") MultipartFile file, boolean updateSupport) throws Exception {
        ExcelResult<AppConfigVo> result = ExcelUtil.importExcel(file.getInputStream(), AppConfigVo.class,
                new AppConfigImportListener(updateSupport));
        return R.ok(result.getAnalysis());
    }

    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) {
        ExcelUtil.exportExcel(List.of(new AppConfigVo()), "APP参数配置管理", AppConfigVo.class, List.of("id"), response);
    }

    @SaCheckPermission("business:appConfig:query")
    @GetMapping("/{id}")
    public R<AppConfigVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(appConfigService.queryById(id));
    }

    @SaCheckPermission("business:appConfig:query")
    @GetMapping("/json/{id}")
    public R<AppConfig> getJson(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(appConfigService.queryJson(id));
    }

    @SaCheckPermission("business:appConfig:add")
    @Log(title = "APP参数配置管理", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody AppConfigSaveBo bo) {
        return toAjax(appConfigService.insertByBo(bo));
    }

    @SaCheckPermission("business:appConfig:edit")
    @Log(title = "APP参数配置管理", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody AppConfigEditBo bo) {
        return toAjax(appConfigService.updateByBo(bo));
    }

    @SaCheckPermission("business:appConfig:remove")
    @Log(title = "APP参数配置管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ids) {
        return toAjax(appConfigService.deleteWithValidByIds(List.of(ids), true));
    }
}
