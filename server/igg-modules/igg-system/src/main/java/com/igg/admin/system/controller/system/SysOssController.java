package com.igg.admin.system.controller.system;


import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.http.HttpUtil;
import com.igg.admin.system.domain.bo.SysOssBo;
import com.igg.admin.system.domain.vo.SysOssExportVo;
import com.igg.admin.system.domain.vo.SysOssUploadVo;
import com.igg.admin.system.domain.vo.SysOssVo;
import com.igg.admin.system.domain.vo.ZipImageUploadResult;
import com.igg.admin.system.service.ISysOssService;
import com.igg.common.core.domain.R;
import com.igg.common.core.utils.MapstructUtils;
import com.igg.common.core.validate.QueryGroup;
import com.igg.excel.utils.ExcelUtil;
import com.igg.log.annotation.Log;
import com.igg.log.enums.BusinessType;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.web.core.BaseController;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 文件上传 控制层
 *
 * @author lcy
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/resource/oss")
public class SysOssController extends BaseController {

    private final ISysOssService ossService;
    @Resource(name = "redisCached")
    private RedissonClient redissonClient;
    /**
     * 查询OSS对象存储列表
     */
    @SaCheckPermission("system:oss:list")
    @GetMapping("/list")
    public TableDataInfo<SysOssVo> list(@Validated(QueryGroup.class) SysOssBo bo, PageQuery pageQuery) {
        return ossService.queryPageList(bo, pageQuery);
    }

    /**
     * 查询OSS对象基于id串
     *
     * @param ossIds OSS对象ID串
     */
    @SaCheckPermission("system:oss:list")
    @GetMapping("/listByIds/{ossIds}")
    public R<List<SysOssVo>> listByIds(@NotEmpty(message = "主键不能为空")
                                       @PathVariable Long[] ossIds) {
        List<SysOssVo> list = ossService.listByIds(Arrays.asList(ossIds));
        return R.ok(list);
    }

    @Log(title = "OSS对象存储", businessType = BusinessType.EXPORT)
    @SaCheckPermission("system:oss:list")
    @PostMapping("/export")
    public void export(SysOssBo bo, HttpServletResponse response) {
        List<SysOssVo> list = ossService.queryList(bo);
        List<SysOssExportVo> exportList =new ArrayList<>();
        if(CollUtil.isNotEmpty( list)){
            list.forEach(vo->{
                SysOssExportVo convert = MapstructUtils.convert(vo, new SysOssExportVo());
                convert.setImage(HttpUtil.downloadBytes(convert.getUrl()));
                exportList.add(convert);
            });
        }
        ExcelUtil.exportExcel(exportList, "文件数据", SysOssExportVo.class, response);
    }
    /**
     * 上传OSS对象存储
     *
     * @param file 文件
     */
    @SaCheckPermission("system:oss:upload")
    @Log(title = "OSS对象存储", businessType = BusinessType.INSERT)
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<SysOssUploadVo> upload(@RequestPart("file") MultipartFile file) {
        if (ObjectUtil.isNull(file)) {
            return R.fail("上传文件不能为空");
        }
        SysOssVo oss = ossService.upload(file);
        SysOssUploadVo uploadVo = new SysOssUploadVo();
        uploadVo.setUrl(oss.getUrl());
        uploadVo.setFileName(oss.getOriginalName());
        uploadVo.setOssId(oss.getUrl());
        return R.ok(uploadVo);
    }
    public static final String ZIP_FILE_RESULT = "zip_file_%s";
    @SaCheckPermission("system:oss:upload")
    @Log(title = "OSS对象存储", businessType = BusinessType.INSERT)
    @PostMapping(value = "/uploadZip", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<Void> uploadZip(@RequestPart("file") MultipartFile file) {
        List<ZipImageUploadResult> zipImageUploadResults = ossService.uploadZip(file);
        String simpleUUID = IdUtil.fastSimpleUUID();
        RBucket<List<ZipImageUploadResult>> bucket = redissonClient.getBucket(String.format(ZIP_FILE_RESULT, simpleUUID));
        bucket.set(zipImageUploadResults, Duration.ofMinutes(1));
        return R.ok(simpleUUID);
    }
    @Log(title = "OSS对象存储", businessType = BusinessType.EXPORT)
    @SaCheckPermission("system:oss:upload")
    @PostMapping("/downloadZip/{id}")
    public void export(@PathVariable String id, HttpServletResponse response) {
        RBucket<List<ZipImageUploadResult>> bucket = redissonClient.getBucket(String.format(ZIP_FILE_RESULT, id));
        List<ZipImageUploadResult> zipImageUploadResults = bucket.getAndDelete();
        ExcelUtil.exportExcel(zipImageUploadResults, "上传图片zip数据", ZipImageUploadResult.class, response);
    }
    /**
     * 下载OSS对象
     *
     * @param ossId OSS对象ID
     */
    @SaCheckPermission("system:oss:download")
    @GetMapping("/download/{ossId}")
    public void download(@PathVariable Long ossId, HttpServletResponse response) throws IOException {
        ossService.download(ossId, response);
    }

    /**
     * 删除OSS对象存储
     *
     * @param ossIds OSS对象ID串
     */
    @SaCheckPermission("system:oss:remove")
    @Log(title = "OSS对象存储", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ossIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ossIds) {
        return toAjax(ossService.deleteWithValidByIds(List.of(ossIds), true));
    }

}
