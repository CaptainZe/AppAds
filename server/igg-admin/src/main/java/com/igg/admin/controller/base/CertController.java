package com.igg.admin.controller.base;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.igg.admin.common.enums.CertTypeEnum;
import com.igg.admin.domain.bo.base.CertEditBo;
import com.igg.admin.domain.bo.base.CertQueryBo;
import com.igg.admin.domain.bo.base.CertSaveBo;
import com.igg.admin.domain.vo.base.CertTypeVo;
import com.igg.admin.domain.vo.base.CertVo;
import com.igg.admin.service.base.CertService;
import com.igg.common.core.domain.R;
import com.igg.idempotent.annotation.RepeatSubmit;
import com.igg.log.annotation.Log;
import com.igg.log.enums.BusinessType;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.Cert;
import com.igg.web.core.BaseController;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 凭证管理
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/cert")
public class CertController extends BaseController {

    private final CertService certService;

    @SaCheckPermission("business:cert:list")
    @GetMapping("/list")
    public TableDataInfo<CertVo> list(CertQueryBo bo, PageQuery pageQuery) {
        return certService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("business:cert:list")
    @GetMapping("/certType")
    public R<List<CertTypeVo>> selectType() {
        return R.ok(CertTypeEnum.getTypeVos());
    }

    @SaCheckPermission("business:cert:list")
    @GetMapping("/select/{type}")
    public R<List<CertVo>> select(@NotNull(message = "类型不能为空") @PathVariable Integer type) {
        CertQueryBo bo = new CertQueryBo();
        bo.setCertType(type);
        return R.ok(certService.querySelect(bo));
    }

    @SaCheckPermission("business:cert:query")
    @GetMapping("/{id}")
    public R<CertVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(certService.queryById(id));
    }

    @SaCheckPermission("business:cert:query")
    @GetMapping("/json/{id}")
    public R<Cert> getJson(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        return R.ok(certService.queryJson(id));
    }

    @SaCheckPermission("business:cert:add")
    @Log(title = "凭证管理", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated @RequestBody CertSaveBo bo) {
        return toAjax(certService.insertByBo(bo));
    }

    @SaCheckPermission("business:cert:edit")
    @Log(title = "凭证管理", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated @RequestBody CertEditBo bo) {
        return toAjax(certService.updateByBo(bo));
    }

    @SaCheckPermission("business:cert:remove")
    @Log(title = "凭证管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ids) {
        return toAjax(certService.deleteWithValidByIds(List.of(ids), true));
    }
}