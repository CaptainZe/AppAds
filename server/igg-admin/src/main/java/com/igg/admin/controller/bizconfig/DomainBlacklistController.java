package com.igg.admin.controller.bizconfig;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.igg.admin.domain.bo.bizconfig.DomainBlacklistEditBo;
import com.igg.admin.domain.bo.bizconfig.DomainBlacklistQueryBo;
import com.igg.admin.domain.bo.bizconfig.DomainBlacklistSaveBo;
import com.igg.admin.domain.vo.bizconfig.DomainBlacklistVo;
import com.igg.admin.service.bizconfig.DomainBlacklistService;
import com.igg.common.core.domain.R;
import com.igg.idempotent.annotation.RepeatSubmit;
import com.igg.log.annotation.Log;
import com.igg.log.enums.BusinessType;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.bizconfig.DomainBlacklist;
import com.igg.web.core.BaseController;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 域名黑名单
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/domainBlacklist")
public class DomainBlacklistController extends BaseController {

    private final DomainBlacklistService domainBlacklistService;

    @SaCheckPermission("business:domainBlacklist:list")
    @GetMapping("/list")
    public TableDataInfo<DomainBlacklistVo> list(DomainBlacklistQueryBo bo, PageQuery pageQuery) {
        return domainBlacklistService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("business:domainBlacklist:query")
    @GetMapping("/{id}")
    public R<DomainBlacklistVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(domainBlacklistService.queryById(id));
    }

    @SaCheckPermission("business:domainBlacklist:query")
    @GetMapping("/json/{id}")
    public R<DomainBlacklist> getJson(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(domainBlacklistService.queryJson(id));
    }

    @SaCheckPermission("business:domainBlacklist:add")
    @Log(title = "域名黑名单", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated @RequestBody DomainBlacklistSaveBo bo) {
        return toAjax(domainBlacklistService.insertByBo(bo));
    }

    @SaCheckPermission("business:domainBlacklist:edit")
    @Log(title = "域名黑名单", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated @RequestBody DomainBlacklistEditBo bo) {
        return toAjax(domainBlacklistService.updateByBo(bo));
    }

    @SaCheckPermission("business:domainBlacklist:remove")
    @Log(title = "域名黑名单", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ids) {
        return toAjax(domainBlacklistService.deleteWithValidByIds(List.of(ids), true));
    }
}
