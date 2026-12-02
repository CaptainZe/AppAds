package com.igg.admin.controller.push;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.igg.admin.domain.bo.push.NoticeConfEditBo;
import com.igg.admin.domain.bo.push.NoticeConfQueryBo;
import com.igg.admin.domain.bo.push.NoticeConfSaveBo;
import com.igg.admin.domain.vo.push.NoticeConfVo;
import com.igg.admin.service.push.NoticeConfService;
import com.igg.common.core.domain.R;
import com.igg.idempotent.annotation.RepeatSubmit;
import com.igg.log.annotation.Log;
import com.igg.log.enums.BusinessType;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.push.NoticeConf;
import com.igg.web.core.BaseController;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 推送任务
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/noticeConf")
public class NoticeConfController extends BaseController {

    private final NoticeConfService noticeConfService;

    @SaCheckPermission("business:noticeConf:list")
    @GetMapping("/list")
    public TableDataInfo<NoticeConfVo> list(NoticeConfQueryBo bo, PageQuery pageQuery) {
        return noticeConfService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("business:noticeConf:query")
    @GetMapping("/{id}")
    public R<NoticeConfVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(noticeConfService.queryById(id));
    }

    @SaCheckPermission("business:noticeConf:query")
    @GetMapping("/json/{id}")
    public R<NoticeConf> getJson(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(noticeConfService.queryJson(id));
    }

    @SaCheckPermission("business:noticeConf:add")
    @Log(title = "推送任务", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated @RequestBody NoticeConfSaveBo bo) {
        return toAjax(noticeConfService.insertByBo(bo));
    }

    @SaCheckPermission("business:noticeConf:edit")
    @Log(title = "推送任务", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated @RequestBody NoticeConfEditBo bo) {
        return toAjax(noticeConfService.updateByBo(bo));
    }

    @SaCheckPermission("business:noticeConf:remove")
    @Log(title = "推送任务", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ids) {
        return toAjax(noticeConfService.deleteWithValidByIds(List.of(ids), true));
    }
}
