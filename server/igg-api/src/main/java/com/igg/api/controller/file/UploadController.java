package com.igg.api.controller.file;

import cn.hutool.core.util.StrUtil;
import com.igg.api.domain.bo.file.UploadSuccessBo;
import com.igg.api.domain.bo.file.UploadSuccessItemBo;
import com.igg.api.domain.bo.file.UploadTokenBo;
import com.igg.api.domain.vo.ResultVo;
import com.igg.api.domain.vo.file.UploadTokenVo;
import com.igg.api.manager.file.FileUploadManager;
import com.igg.api.service.base.PackageConfigService;
import com.igg.common.core.domain.R;
import com.igg.common.core.domain.model.HeaderRequest;
import com.igg.common.core.helper.LoginApiHelper;
import com.igg.common.core.utils.ToolUtils;
import com.igg.core.OssClient;
import com.igg.entity.GcsTokenVo;
import com.igg.mybatis.domain.PackageConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

/**
 * 客户端文件上传（token / success）
 */
@Tag(name = "文件上传")
@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/api/file")
public class UploadController {

    private final FileUploadManager fileUploadManager;
    private final PackageConfigService packageConfigService;
    private final OssClient ossClient;

    @Operation(summary = "申请上传 token")
    @PostMapping("/token")
    public R<UploadTokenVo> token(@Validated @RequestBody UploadTokenBo bo) {
        HeaderRequest header = LoginApiHelper.getHeaderRequest();
        UploadTokenVo vo = new UploadTokenVo();
        vo.setServerTime(ToolUtils.getCurrentTime());
        vo.setBucket(ossClient.getDefaultBucket());
        vo.setDomain(resolveDomain(header.getPackageName()));

        if (bo.getApplyToken() != null && bo.getApplyToken() > 0) {
            GcsTokenVo token = resolveGcsToken();
            if (token != null) {
                vo.setToken(token.getToken());
                vo.setExpire(token.getExpire());
            }
        }

        String existPath = fileUploadManager.checkUploadRecord(bo.getFileKey());
        if (StrUtil.isNotBlank(existPath)) {
            vo.setExist(1);
            vo.setPath(existPath);
            return R.data(vo);
        }

        vo.setExist(0);
        vo.setPath(ossClient.genUploadPath(bo.getName(), bo.getFileType()));
        return R.data(vo);
    }

    @Operation(summary = "上传成功回调")
    @PostMapping("/success")
    public R<ResultVo<Boolean>> success(@Validated @RequestBody UploadSuccessBo bo) {
        HeaderRequest header = LoginApiHelper.getHeaderRequest();
        String domain = resolveDomain(header.getPackageName());
        for (UploadSuccessItemBo item : bo.getContent()) {
            if (item == null) {
                continue;
            }
            fileUploadManager.confirmUpload(item.getFileKey(), item.getPath(), domain);
        }
        return R.data(ResultVo.data(true));
    }

    private GcsTokenVo resolveGcsToken() {
        GcsTokenVo cached = fileUploadManager.getCachedGcsToken();
        if (cached != null && StrUtil.isNotBlank(cached.getToken())
                && cached.getExpire() != null && cached.getExpire() > System.currentTimeMillis()) {
            return cached;
        }
        GcsTokenVo fresh = ossClient.getGcsToken();
        fileUploadManager.cacheGcsToken(fresh);
        return fresh;
    }

    private String resolveDomain(String packageName) {
        PackageConfig config = packageConfigService.getPackageConfig(packageName);
        if (Objects.nonNull(config) && StrUtil.isNotBlank(config.getGcsDomain())) {
            return config.getGcsDomain();
        }
        return ossClient.getAgentDomain();
    }
}
