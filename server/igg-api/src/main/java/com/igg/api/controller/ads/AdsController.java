package com.igg.api.controller.ads;

import com.igg.api.domain.bo.ads.CheckUserTypeBo;
import com.igg.api.domain.vo.ads.CheckUserTypeVo;
import com.igg.api.manager.ads.AdsManager;
import com.igg.common.core.domain.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 广告相关
 */
@Tag(name = "广告相关接口")
@Slf4j
@RestController
@RequestMapping("/api/ads")
@RequiredArgsConstructor
public class AdsController {

    private final AdsManager adsManager;

    @Operation(summary = "判定用户类型（广告/自然）")
    @PostMapping("/checkUserType")
    public R<CheckUserTypeVo> checkUserType(@RequestBody(required = false) CheckUserTypeBo bo) {
        return R.data(adsManager.checkUserType(bo == null ? new CheckUserTypeBo() : bo));
    }
}
