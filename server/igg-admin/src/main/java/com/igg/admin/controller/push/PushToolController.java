package com.igg.admin.controller.push;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.util.StrUtil;
import com.igg.admin.service.push.PushToolProxyService;
import com.igg.common.core.domain.R;
import com.igg.common.core.exception.base.BaseException;
import com.igg.log.annotation.Log;
import com.igg.log.enums.BusinessType;
import com.igg.web.core.BaseController;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 推送工具：转发到 igg-api（页面需登录；api 侧无鉴权）
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/business/pushTool")
public class PushToolController extends BaseController {

    private final PushToolProxyService pushToolProxyService;

    @SaCheckPermission("business:pushTool:exec")
    @Log(title = "推送工具-刷用户队列", businessType = BusinessType.OTHER)
    @PostMapping("/refreshUserCache")
    public R<Map<String, Object>> refreshUserCache(@RequestBody Map<String, Object> body) {
        String packageId = body == null ? null : String.valueOf(body.getOrDefault("packageId", ""));
        if (StrUtil.isBlank(packageId) || "null".equals(packageId)) {
            throw new BaseException("packageId 不能为空");
        }
        return pushToolProxyService.refreshUserCache(packageId.trim());
    }

    @SaCheckPermission("business:pushTool:exec")
    @Log(title = "推送工具-指定用户", businessType = BusinessType.OTHER)
    @PostMapping("/testPush")
    public R<Map<String, Object>> testPush(@RequestBody Map<String, Object> body) {
        if (body == null || body.get("userId") == null) {
            throw new BaseException("userId 不能为空");
        }
        Long userId;
        try {
            userId = Long.valueOf(String.valueOf(body.get("userId")));
        } catch (NumberFormatException e) {
            throw new BaseException("userId 无效");
        }
        if (body.get("pushDataType") == null || StrUtil.isBlank(String.valueOf(body.get("pushDataType")))) {
            throw new BaseException("pushDataType 不能为空");
        }
        Integer pushDataType;
        try {
            pushDataType = Integer.valueOf(String.valueOf(body.get("pushDataType")));
        } catch (NumberFormatException e) {
            throw new BaseException("pushDataType 无效");
        }
        Integer noticeType = null;
        if (body.get("noticeType") != null && StrUtil.isNotBlank(String.valueOf(body.get("noticeType")))) {
            try {
                noticeType = Integer.valueOf(String.valueOf(body.get("noticeType")));
            } catch (NumberFormatException e) {
                throw new BaseException("noticeType 无效");
            }
        }
        return pushToolProxyService.testPush(userId, pushDataType, noticeType);
    }

    @SaCheckPermission("business:pushTool:list")
    @GetMapping("/queueLen")
    public R<Map<String, Object>> queueLen() {
        return pushToolProxyService.queueLen();
    }
}
