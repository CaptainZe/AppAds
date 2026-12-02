package com.igg.admin.controller.toolbox;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.util.StrUtil;
import com.igg.admin.service.push.NoticeVideoService;
import com.igg.admin.service.toolbox.ToolboxMigrateService;
import com.igg.common.core.domain.R;
import com.igg.common.core.exception.base.BaseException;
import com.igg.log.annotation.Log;
import com.igg.log.enums.BusinessType;
import com.igg.web.core.BaseController;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 工具箱：业务外临时工具 / 数据迁移 / 修复
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/toolbox")
public class ToolboxController extends BaseController {

    private final ToolboxMigrateService toolboxMigrateService;
    private final NoticeVideoService noticeVideoService;

    /**
     * 导入 app-vd 推送文案 JSON（数组；title/body 为字符串化 lang 数组；不做翻译）
     */
    @SaCheckPermission("toolbox:migrate:importContent")
    @Log(title = "工具箱-导入VD文案", businessType = BusinessType.IMPORT)
    @PostMapping(value = "/migrate/noticeContent", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<String> importVdContent(@RequestParam("packageId") String packageId,
                                     @RequestPart("file") MultipartFile file) throws Exception {
        String analysis = toolboxMigrateService.importVdContents(packageId, readUtf8(file));
        return R.ok(analysis, analysis);
    }

    /**
     * 导入 app-vd 推送视频 JSON（image_url 仅转存本站且不写 org；失败整条跳过；url 原样；不压缩）
     */
    @SaCheckPermission("toolbox:migrate:importVideo")
    @Log(title = "工具箱-导入VD视频", businessType = BusinessType.IMPORT)
    @PostMapping(value = "/migrate/noticeVideo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<String> importVdVideo(@RequestParam("packageId") String packageId,
                                   @RequestPart("file") MultipartFile file) throws Exception {
        String analysis = toolboxMigrateService.importVdVideos(packageId, readUtf8(file));
        return R.ok(analysis, analysis);
    }

    /**
     * 推送视频封面异步压缩（不对新外链做转存；转存只在导入时）
     */
    @SaCheckPermission("toolbox:migrate:compressImage")
    @Log(title = "工具箱-视频封面压缩", businessType = BusinessType.OTHER)
    @PostMapping("/migrate/compressImage")
    public R<Void> compressImage(@RequestBody(required = false) Map<String, Object> body) {
        Long assignId = null;
        if (body != null && body.get("assignId") != null
            && StrUtil.isNotBlank(String.valueOf(body.get("assignId")))) {
            try {
                assignId = Long.valueOf(String.valueOf(body.get("assignId")));
            } catch (NumberFormatException e) {
                throw new BaseException("assignId 无效");
            }
        }
        noticeVideoService.compressImageAsync(assignId);
        return R.ok();
    }

    private static String readUtf8(MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new BaseException("请上传 JSON 文件");
        }
        return new String(file.getBytes(), StandardCharsets.UTF_8);
    }
}
