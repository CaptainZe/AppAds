package com.igg.admin.controller.base;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.igg.admin.common.utils.AppCopyExcelHelper;
import com.igg.admin.domain.bo.base.AppCopyEditBo;
import com.igg.admin.domain.bo.base.AppCopyQueryBo;
import com.igg.admin.domain.bo.base.AppCopySaveBo;
import com.igg.admin.domain.vo.base.AppCopyExcelVo;
import com.igg.admin.domain.vo.base.AppCopyVo;
import com.igg.admin.listener.AppCopyImportListener;
import com.igg.admin.service.base.AppCopyService;
import com.igg.common.core.domain.R;
import com.igg.excel.core.ExcelResult;
import com.igg.excel.utils.ExcelUtil;
import com.igg.idempotent.annotation.RepeatSubmit;
import com.igg.log.annotation.Log;
import com.igg.log.enums.BusinessType;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.AppCopy;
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
 * 文案管理
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/appCopy")
public class AppCopyController extends BaseController {

    private final AppCopyService appCopyService;

    @SaCheckPermission("business:appCopy:list")
    @GetMapping("/list")
    public TableDataInfo<AppCopyVo> list(AppCopyQueryBo bo, PageQuery pageQuery) {
        return appCopyService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("business:appCopy:export")
    @Log(title = "文案管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(AppCopyQueryBo bo, HttpServletResponse response) {
        List<AppCopyExcelVo> list = appCopyService.queryExcelVoList(bo);
        ExcelUtil.exportExcel(list, "文案管理", AppCopyExcelVo.class,
                AppCopyExcelHelper.excludeExportFieldNames(AppCopyExcelVo.class), response);
    }

    @Log(title = "文案管理", businessType = BusinessType.IMPORT)
    @SaCheckPermission("business:appCopy:import")
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<Void> importData(@RequestPart("file") MultipartFile file, boolean updateSupport) throws Exception {
        ExcelResult<AppCopyExcelVo> result = ExcelUtil.importExcel(file.getInputStream(), AppCopyExcelVo.class,
                new AppCopyImportListener(updateSupport));
        String analysis = result.getAnalysis();
        appCopyService.refreshCache();
        return R.ok(analysis);
    }

    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) {
        AppCopyExcelVo vo = new AppCopyExcelVo();
        ExcelUtil.exportExcel(List.of(vo), "文案管理", AppCopyExcelVo.class,
                AppCopyExcelHelper.excludeExportFieldNames(AppCopyExcelVo.class), response);
    }

    @SaCheckPermission("business:appCopy:query")
    @GetMapping("/{id}")
    public R<AppCopyVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(appCopyService.queryById(id));
    }

    @SaCheckPermission("business:appCopy:query")
    @GetMapping("/json/{id}")
    public R<AppCopy> getJson(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(appCopyService.queryJson(id));
    }

    @SaCheckPermission("business:appCopy:add")
    @Log(title = "文案管理", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated @RequestBody AppCopySaveBo bo) {
        return toAjax(appCopyService.insertByBo(bo));
    }

    @SaCheckPermission("business:appCopy:edit")
    @Log(title = "文案管理", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated @RequestBody AppCopyEditBo bo) {
        return toAjax(appCopyService.updateByBo(bo));
    }

    @SaCheckPermission("business:appCopy:remove")
    @Log(title = "文案管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ids) {
        return toAjax(appCopyService.deleteWithValidByIds(List.of(ids), true));
    }
}
