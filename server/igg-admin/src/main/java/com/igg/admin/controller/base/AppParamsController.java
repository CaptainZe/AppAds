package com.igg.admin.controller.base;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.igg.admin.domain.bo.base.AppParamsEditBo;
import com.igg.admin.domain.bo.base.AppParamsQueryBo;
import com.igg.admin.domain.bo.base.AppParamsSaveBo;
import com.igg.admin.domain.vo.base.AppParamsVo;
import com.igg.admin.service.base.AppParamsService;
import com.igg.common.core.domain.R;
import com.igg.idempotent.annotation.RepeatSubmit;
import com.igg.log.annotation.Log;
import com.igg.log.enums.BusinessType;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.AppParams;
import com.igg.web.core.BaseController;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/appParams")
public class AppParamsController extends BaseController {

    private final AppParamsService appParamsService;

    @SaCheckPermission("business:appParams:list")
    @GetMapping("/list")
    public TableDataInfo<AppParamsVo> list(AppParamsQueryBo bo, PageQuery pageQuery) {
        return appParamsService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("business:appParams:query")
    @GetMapping("/{id}")
    public R<AppParamsVo> getInfo(@NotNull(message = "id required") @PathVariable Long id) {
        return R.ok(appParamsService.queryById(id));
    }

    @SaCheckPermission("business:appParams:query")
    @GetMapping("/json/{id}")
    public R<AppParams> getJson(@NotNull(message = "id required") @PathVariable Long id) {
        return R.ok(appParamsService.queryJson(id));
    }

    @SaCheckPermission("business:appParams:add")
    @Log(title = "客户端参数", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping
    public R<Void> add(@Validated @RequestBody AppParamsSaveBo bo) {
        return toAjax(appParamsService.insertByBo(bo));
    }

    @SaCheckPermission("business:appParams:edit")
    @Log(title = "客户端参数", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping
    public R<Void> edit(@Validated @RequestBody AppParamsEditBo bo) {
        return toAjax(appParamsService.updateByBo(bo));
    }

    @SaCheckPermission("business:appParams:remove")
    @Log(title = "客户端参数", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "ids required") @PathVariable Long[] ids) {
        return toAjax(appParamsService.deleteWithValidByIds(List.of(ids), true));
    }
}
