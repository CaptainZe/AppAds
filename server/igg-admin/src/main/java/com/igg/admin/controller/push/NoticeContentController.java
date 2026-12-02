package com.igg.admin.controller.push;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.igg.admin.common.utils.AppCopyExcelHelper;
import com.igg.admin.domain.bo.push.NoticeContentEditBo;
import com.igg.admin.domain.bo.push.NoticeContentQueryBo;
import com.igg.admin.domain.bo.push.NoticeContentSaveBo;
import com.igg.admin.domain.vo.push.NoticeContentExcelVo;
import com.igg.admin.domain.vo.push.NoticeContentVo;
import com.igg.admin.listener.NoticeContentImportListener;
import com.igg.admin.service.push.NoticeContentService;
import com.igg.common.core.domain.R;
import com.igg.excel.core.ExcelResult;
import com.igg.excel.utils.ExcelUtil;
import com.igg.idempotent.annotation.RepeatSubmit;
import com.igg.log.annotation.Log;
import com.igg.log.enums.BusinessType;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.push.NoticeContent;
import com.igg.web.core.BaseController;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 推送文案
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/noticeContent")
public class NoticeContentController extends BaseController {

    private final NoticeContentService noticeContentService;

    @SaCheckPermission("business:noticeContent:list")
    @GetMapping("/list")
    public TableDataInfo<NoticeContentVo> list(NoticeContentQueryBo bo, PageQuery pageQuery) {
        return noticeContentService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("business:noticeContent:export")
    @Log(title = "推送文案", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(NoticeContentQueryBo bo, HttpServletResponse response) {
        List<NoticeContentExcelVo> list = noticeContentService.queryExcelVoList(bo);
        ExcelUtil.exportExcel(list, "推送文案", NoticeContentExcelVo.class,
                AppCopyExcelHelper.excludeMultiLangOnly(NoticeContentExcelVo.class), response);
    }

    @SaCheckPermission("business:noticeContent:import")
    @Log(title = "推送文案", businessType = BusinessType.IMPORT)
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<Void> importData(@RequestPart("file") MultipartFile file, boolean updateSupport) throws Exception {
        ExcelResult<NoticeContentExcelVo> result = ExcelUtil.importExcel(file.getInputStream(), NoticeContentExcelVo.class,
                new NoticeContentImportListener(updateSupport));
        return R.ok(result.getAnalysis());
    }

    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) {
        ExcelUtil.exportExcel(List.of(new NoticeContentExcelVo()), "推送文案", NoticeContentExcelVo.class,
                AppCopyExcelHelper.excludeMultiLangOnly(NoticeContentExcelVo.class), response);
    }

    @SaCheckPermission("business:noticeContent:query")
    @GetMapping("/{id}")
    public R<NoticeContentVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(noticeContentService.queryById(id));
    }

    @SaCheckPermission("business:noticeContent:query")
    @GetMapping("/json/{id}")
    public R<NoticeContent> getJson(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(noticeContentService.queryJson(id));
    }

    @SaCheckPermission("business:noticeContent:add")
    @Log(title = "推送文案", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated @RequestBody NoticeContentSaveBo bo) {
        return toAjax(noticeContentService.insertByBo(bo));
    }

    @SaCheckPermission("business:noticeContent:edit")
    @Log(title = "推送文案", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated @RequestBody NoticeContentEditBo bo) {
        return toAjax(noticeContentService.updateByBo(bo));
    }

    @SaCheckPermission("business:noticeContent:remove")
    @Log(title = "推送文案", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ids) {
        return toAjax(noticeContentService.deleteWithValidByIds(List.of(ids), true));
    }
}
