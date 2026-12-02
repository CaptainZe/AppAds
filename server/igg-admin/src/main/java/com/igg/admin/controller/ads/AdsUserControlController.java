package com.igg.admin.controller.ads;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.igg.admin.domain.bo.ads.AdsUserControlEditBo;
import com.igg.admin.domain.bo.ads.AdsUserControlQueryBo;
import com.igg.admin.domain.bo.ads.AdsUserControlSaveBo;
import com.igg.admin.domain.vo.ads.AdsRedisMarkVo;
import com.igg.admin.domain.vo.ads.AdsUserControlVo;
import com.igg.admin.service.ads.AdsUserControlService;
import com.igg.common.core.domain.R;
import com.igg.idempotent.annotation.RepeatSubmit;
import com.igg.log.annotation.Log;
import com.igg.log.enums.BusinessType;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.ads.AdsUserControl;
import com.igg.web.core.BaseController;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 广告用户控制
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/adsUserControl")
public class AdsUserControlController extends BaseController {

    private final AdsUserControlService adsUserControlService;

    @SaCheckPermission("business:adsUserControl:list")
    @GetMapping("/list")
    public TableDataInfo<AdsUserControlVo> list(AdsUserControlQueryBo bo, PageQuery pageQuery) {
        return adsUserControlService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("business:adsUserControl:query")
    @GetMapping("/redisMark/{id}")
    public R<AdsRedisMarkVo> redisMark(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(adsUserControlService.queryRedisMark(id));
    }

    @SaCheckPermission("business:adsUserControl:edit")
    @Log(title = "广告用户控制-清空整包标记", businessType = BusinessType.CLEAN)
    @DeleteMapping("/redisMark/package/{id}")
    public R<Void> clearRedisPackage(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        adsUserControlService.clearRedisPackageMark(id);
        return R.ok();
    }

    @SaCheckPermission("business:adsUserControl:edit")
    @Log(title = "广告用户控制-清空版本标记", businessType = BusinessType.CLEAN)
    @DeleteMapping("/redisMark/version/{id}")
    public R<Void> clearRedisPackageVersion(
        @NotNull(message = "主键不能为空") @PathVariable Long id,
        @NotBlank(message = "应用版本不能为空") @RequestParam String appVersion) {
        adsUserControlService.clearRedisPackageVersionMark(id, appVersion);
        return R.ok();
    }

    @SaCheckPermission("business:adsUserControl:query")
    @GetMapping("/{id}")
    public R<AdsUserControlVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(adsUserControlService.queryById(id));
    }

    @SaCheckPermission("business:adsUserControl:query")
    @GetMapping("/json/{id}")
    public R<AdsUserControl> getJson(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(adsUserControlService.queryJson(id));
    }

    @SaCheckPermission("business:adsUserControl:add")
    @Log(title = "广告用户控制", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated @RequestBody AdsUserControlSaveBo bo) {
        return toAjax(adsUserControlService.insertByBo(bo));
    }

    @SaCheckPermission("business:adsUserControl:edit")
    @Log(title = "广告用户控制", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated @RequestBody AdsUserControlEditBo bo) {
        return toAjax(adsUserControlService.updateByBo(bo));
    }

    @SaCheckPermission("business:adsUserControl:remove")
    @Log(title = "广告用户控制", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ids) {
        return toAjax(adsUserControlService.deleteWithValidByIds(List.of(ids), true));
    }
}
