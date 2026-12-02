package com.igg.admin.controller.push;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.igg.admin.domain.bo.push.NoticeVideoEditBo;
import com.igg.admin.domain.bo.push.NoticeVideoQueryBo;
import com.igg.admin.domain.bo.push.NoticeVideoSaveBo;
import com.igg.admin.domain.vo.push.NoticeVideoExcelVo;
import com.igg.admin.domain.vo.push.NoticeVideoVo;
import com.igg.admin.listener.NoticeVideoImportListener;
import com.igg.admin.service.push.NoticeVideoService;
import com.igg.common.core.domain.R;
import com.igg.excel.core.ExcelResult;
import com.igg.excel.utils.ExcelUtil;
import com.igg.idempotent.annotation.RepeatSubmit;
import com.igg.log.annotation.Log;
import com.igg.log.enums.BusinessType;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.push.NoticeVideo;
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
 * 推送视频
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/noticeVideo")
public class NoticeVideoController extends BaseController {

    private final NoticeVideoService noticeVideoService;

    @SaCheckPermission("business:noticeVideo:list")
    @GetMapping("/list")
    public TableDataInfo<NoticeVideoVo> list(NoticeVideoQueryBo bo, PageQuery pageQuery) {
        return noticeVideoService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("business:noticeVideo:export")
    @Log(title = "推送视频", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(NoticeVideoQueryBo bo, HttpServletResponse response) {
        List<NoticeVideoExcelVo> list = noticeVideoService.queryExcelVoList(bo);
        ExcelUtil.exportExcel(list, "推送视频", NoticeVideoExcelVo.class, response);
    }

    @SaCheckPermission("business:noticeVideo:import")
    @Log(title = "推送视频", businessType = BusinessType.IMPORT)
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<Void> importData(@RequestPart("file") MultipartFile file, boolean updateSupport) throws Exception {
        ExcelResult<NoticeVideoExcelVo> result = ExcelUtil.importExcel(file.getInputStream(), NoticeVideoExcelVo.class,
                new NoticeVideoImportListener(updateSupport));
        return R.ok(result.getAnalysis());
    }

    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) {
        ExcelUtil.exportExcel(List.of(new NoticeVideoExcelVo()), "推送视频", NoticeVideoExcelVo.class, response);
    }

    @SaCheckPermission("business:noticeVideo:query")
    @GetMapping("/{id}")
    public R<NoticeVideoVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(noticeVideoService.queryById(id));
    }

    @SaCheckPermission("business:noticeVideo:query")
    @GetMapping("/json/{id}")
    public R<NoticeVideo> getJson(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(noticeVideoService.queryJson(id));
    }

    @SaCheckPermission("business:noticeVideo:add")
    @Log(title = "推送视频", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated @RequestBody NoticeVideoSaveBo bo) {
        return toAjax(noticeVideoService.insertByBo(bo));
    }

    @SaCheckPermission("business:noticeVideo:edit")
    @Log(title = "推送视频", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated @RequestBody NoticeVideoEditBo bo) {
        return toAjax(noticeVideoService.updateByBo(bo));
    }

    @SaCheckPermission("business:noticeVideo:remove")
    @Log(title = "推送视频", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ids) {
        return toAjax(noticeVideoService.deleteWithValidByIds(List.of(ids), true));
    }
}
