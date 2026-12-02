package com.igg.api.controller.sys;

import com.igg.api.domain.vo.sys.AppParamsVo;
import com.igg.api.domain.vo.sys.CheckVersionVo;
import com.igg.api.domain.vo.sys.DomainBlacklistVo;
import com.igg.api.domain.vo.sys.ShortcutBookmarkVo;
import com.igg.api.manager.sys.SysManager;
import com.igg.common.core.domain.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 通用接口
 */
@Tag(name = "通用接口")
@RestController
@RequestMapping("/api/sys")
@RequiredArgsConstructor
@Slf4j
public class SysController {

    private final SysManager sysManager;

    @Operation(summary = "版本检测")
    @PostMapping(value = "/checkAppVersion")
    public R<CheckVersionVo> checkAppVersion() {
        return R.data(sysManager.checkVersion());
    }

    @Operation(summary = "获取客户端参数")
    @PostMapping(value = "/appParams")
    public R<AppParamsVo> appParams() {
        return R.data(sysManager.appParams());
    }

    @Operation(summary = "获取系统快捷书签")
    @PostMapping(value = "/shortcutBookmark/get")
    public R<ShortcutBookmarkVo> getShortcutBookmark() {
        return R.data(sysManager.getShortcutBookmark());
    }

    @Operation(summary = "获取视频下载域名黑名单")
    @PostMapping(value = "/videoBlackList/get")
    public R<DomainBlacklistVo> getVideoBlackList() {
        return R.data(sysManager.getVideoBlackList());
    }
}
