package com.igg.admin.controller.bizconfig;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.igg.admin.domain.bo.bizconfig.ShortcutBookmarkEditBo;
import com.igg.admin.domain.bo.bizconfig.ShortcutBookmarkQueryBo;
import com.igg.admin.domain.bo.bizconfig.ShortcutBookmarkSaveBo;
import com.igg.admin.domain.vo.bizconfig.ShortcutBookmarkVo;
import com.igg.admin.service.bizconfig.ShortcutBookmarkService;
import com.igg.common.core.domain.R;
import com.igg.idempotent.annotation.RepeatSubmit;
import com.igg.log.annotation.Log;
import com.igg.log.enums.BusinessType;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.bizconfig.ShortcutBookmark;
import com.igg.web.core.BaseController;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 快捷书签
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/shortcutBookmark")
public class ShortcutBookmarkController extends BaseController {

    private final ShortcutBookmarkService shortcutBookmarkService;

    @SaCheckPermission("business:shortcutBookmark:list")
    @GetMapping("/list")
    public TableDataInfo<ShortcutBookmarkVo> list(ShortcutBookmarkQueryBo bo, PageQuery pageQuery) {
        return shortcutBookmarkService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("business:shortcutBookmark:query")
    @GetMapping("/{id}")
    public R<ShortcutBookmarkVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(shortcutBookmarkService.queryById(id));
    }

    @SaCheckPermission("business:shortcutBookmark:query")
    @GetMapping("/json/{id}")
    public R<ShortcutBookmark> getJson(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(shortcutBookmarkService.queryJson(id));
    }

    @SaCheckPermission("business:shortcutBookmark:add")
    @Log(title = "快捷书签", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated @RequestBody ShortcutBookmarkSaveBo bo) {
        return toAjax(shortcutBookmarkService.insertByBo(bo));
    }

    @SaCheckPermission("business:shortcutBookmark:edit")
    @Log(title = "快捷书签", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated @RequestBody ShortcutBookmarkEditBo bo) {
        return toAjax(shortcutBookmarkService.updateByBo(bo));
    }

    @SaCheckPermission("business:shortcutBookmark:remove")
    @Log(title = "快捷书签", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ids) {
        return toAjax(shortcutBookmarkService.deleteWithValidByIds(List.of(ids), true));
    }
}
