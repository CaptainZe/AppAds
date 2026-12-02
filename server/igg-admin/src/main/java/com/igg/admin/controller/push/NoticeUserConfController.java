package com.igg.admin.controller.push;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.igg.admin.domain.bo.push.NoticeUserConfEditBo;
import com.igg.admin.domain.bo.push.NoticeUserConfQueryBo;
import com.igg.admin.domain.bo.push.NoticeUserConfSaveBo;
import com.igg.admin.domain.vo.push.NoticeUserConfVo;
import com.igg.admin.service.push.NoticeUserConfService;
import com.igg.common.core.domain.R;
import com.igg.idempotent.annotation.RepeatSubmit;
import com.igg.log.annotation.Log;
import com.igg.log.enums.BusinessType;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.push.NoticeUserConf;
import com.igg.web.core.BaseController;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 推送用户队列配置
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/noticeUserConf")
public class NoticeUserConfController extends BaseController {

    private final NoticeUserConfService noticeUserConfService;

    @SaCheckPermission("business:noticeUserConf:list")
    @GetMapping("/list")
    public TableDataInfo<NoticeUserConfVo> list(NoticeUserConfQueryBo bo, PageQuery pageQuery) {
        return noticeUserConfService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("business:noticeUserConf:query")
    @GetMapping("/{id}")
    public R<NoticeUserConfVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(noticeUserConfService.queryById(id));
    }

    @SaCheckPermission("business:noticeUserConf:query")
    @GetMapping("/json/{id}")
    public R<NoticeUserConf> getJson(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(noticeUserConfService.queryJson(id));
    }

    @SaCheckPermission("business:noticeUserConf:add")
    @Log(title = "用户队列配置", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated @RequestBody NoticeUserConfSaveBo bo) {
        return toAjax(noticeUserConfService.insertByBo(bo));
    }

    @SaCheckPermission("business:noticeUserConf:edit")
    @Log(title = "用户队列配置", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated @RequestBody NoticeUserConfEditBo bo) {
        return toAjax(noticeUserConfService.updateByBo(bo));
    }

    @SaCheckPermission("business:noticeUserConf:remove")
    @Log(title = "用户队列配置", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ids) {
        return toAjax(noticeUserConfService.deleteWithValidByIds(List.of(ids), true));
    }
}
