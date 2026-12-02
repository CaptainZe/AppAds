package com.igg.admin.system.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.igg.admin.system.domain.SysOss;
import com.igg.admin.system.domain.bo.SysOssBo;
import com.igg.admin.system.domain.vo.SysOssVo;
import com.igg.admin.system.domain.vo.ZipImageUploadResult;
import com.igg.admin.system.mapper.SysOssMapper;
import com.igg.admin.system.service.ISysOssService;
import com.igg.common.core.constant.CacheNames;
import com.igg.common.core.exception.ServiceException;
import com.igg.common.core.service.OssService;
import com.igg.common.core.utils.MapstructUtils;
import com.igg.common.core.utils.SpringUtils;
import com.igg.common.core.utils.StringUtils;
import com.igg.common.core.utils.file.FileUtils;
import com.igg.core.OssClient;
import com.igg.entity.UploadResult;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.utils.ContentTypeUtils;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * 文件上传 服务层实现
 *
 * @author lcy
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class SysOssServiceImpl implements ISysOssService, OssService {

    private final SysOssMapper baseMapper;
    private final OssClient ossClient;

    // 支持的图片后缀
    private static final Set<String> IMAGE_SUFFIXES = new HashSet<>(Arrays.asList(
            "jpg", "jpeg", "png", "gif", "bmp", "webp"
    ));

    @Override
    public TableDataInfo<SysOssVo> queryPageList(SysOssBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<SysOss> lqw = buildQueryWrapper(bo);
        Page<SysOssVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    public List<SysOssVo> queryList(SysOssBo bo) {
        LambdaQueryWrapper<SysOss> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    @Override
    public List<ZipImageUploadResult> uploadZip(MultipartFile zipFile) {
        log.info("上传zip文件:{}", zipFile.getName());
        List<ZipImageUploadResult> results = new ArrayList<>();

        // 1. 基础校验
        if (zipFile.isEmpty()) {
            results.add(ZipImageUploadResult.builder()
                    .originalFileName("")
                    .success(false)
                    .errorMsg("上传的ZIP文件为空")
                    .build());
            return results;
        }

        // 验证文件类型
        String originalFilename = zipFile.getOriginalFilename();
        if (originalFilename == null || !originalFilename.endsWith(".zip")) {
            results.add(ZipImageUploadResult.builder()
                    .originalFileName(originalFilename)
                    .success(false)
                    .errorMsg("上传的文件不是ZIP格式")
                    .build());
            return results;
        }

        ZipInputStream zipInputStream = null;
        try {
            // 2. 读取ZIP文件流
            zipInputStream = new ZipInputStream(zipFile.getInputStream(), StandardCharsets.ISO_8859_1);
        } catch (IOException e) {
            results.add(ZipImageUploadResult.builder()
                    .originalFileName(originalFilename)
                    .success(false)
                    .errorMsg("上传的文件不是ZIP格式")
                    .build());
            return results;
        }
        try {
            ZipEntry zipEntry;
            // 3. 遍历ZIP内的所有文件
            while ((zipEntry = zipInputStream.getNextEntry()) != null) {
                // 跳过目录
                if (zipEntry.isDirectory()) {
                    continue;
                }
                String entryName = zipEntry.getName();
                // 获取文件后缀（小写）
                String suffix = FileUtil.extName(entryName).toLowerCase();

                // 4. 筛选图片文件
                if (!IMAGE_SUFFIXES.contains(suffix)) {
                    log.info("跳过非图片文件: {}", entryName);
                    continue;
                }

                try {
                    // 5. 读取图片文件内容
                    byte[] imageBytes = zipInputStream.readAllBytes();
                    if (imageBytes.length == 0) {
                        results.add(ZipImageUploadResult.builder()
                                .originalFileName(entryName)
                                .success(false)
                                .errorMsg("图片文件内容为空")
                                .build());
                        continue;
                    }
                    // 6. 获取Content-Type
                    String contentType = ContentTypeUtils.getContentType(suffix);
                    // 7. 上传到OSS
                    String ossUrl = ossClient.upload(imageBytes, OssClient.genUserUploadKey(suffix), contentType);
                    // 8. 封装结果
                    if (StrUtil.isNotBlank(ossUrl)) {
                        results.add(ZipImageUploadResult.builder()
                                .originalFileName(entryName)
                                .ossUrl(ossUrl)
                                .success(true)
                                .build());
                    } else {
                        results.add(ZipImageUploadResult.builder()
                                .originalFileName(entryName)
                                .success(false)
                                .errorMsg("上传OSS失败")
                                .build());
                    }

                } catch (Exception e) {
                    log.error("处理图片文件失败: {}", entryName, e);
                    results.add(ZipImageUploadResult.builder()
                            .originalFileName(entryName)
                            .success(false)
                            .errorMsg("处理失败: " + e.getMessage())
                            .build());
                }
            }
        } catch (IOException e) {
            log.error("解压ZIP文件失败", e);
        } finally {
            // 关闭流
            IoUtil.close(zipInputStream);
        }
        return results;
    }

    @Override
    public List<SysOssVo> listByIds(Collection<Long> ossIds) {
        return baseMapper.selectVoBatchIds(ossIds);
    }

    private LambdaQueryWrapper<SysOss> buildQueryWrapper(SysOssBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<SysOss> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getFileName()), SysOss::getFileName, bo.getFileName());
        lqw.like(StringUtils.isNotBlank(bo.getOriginalName()), SysOss::getOriginalName, bo.getOriginalName());
        lqw.eq(StringUtils.isNotBlank(bo.getFileSuffix()), SysOss::getFileSuffix, bo.getFileSuffix());
        lqw.eq(StringUtils.isNotBlank(bo.getUrl()), SysOss::getUrl, bo.getUrl());
        lqw.between(params.get("beginCreateTime") != null && params.get("endCreateTime") != null,
                SysOss::getCreateTime, params.get("beginCreateTime"), params.get("endCreateTime"));
        lqw.eq(ObjectUtil.isNotNull(bo.getCreateBy()), SysOss::getCreateBy, bo.getCreateBy());
        lqw.eq(StringUtils.isNotBlank(bo.getService()), SysOss::getService, bo.getService());
        lqw.orderByDesc(SysOss::getOssId);
        return lqw;
    }

    @Cacheable(cacheNames = CacheNames.SYS_OSS, key = "#ossId")
    @Override
    public SysOssVo getById(Long ossId) {
        return baseMapper.selectVoById(ossId);
    }

    @Override
    public void download(Long ossId, HttpServletResponse response) throws IOException {
        SysOssVo sysOss = SpringUtils.getAopProxy(this).getById(ossId);
        if (ObjectUtil.isNull(sysOss)) {
            throw new ServiceException("文件数据不存在!");
        }
        FileUtils.setAttachmentResponseHeader(response, sysOss.getOriginalName());
        response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE + "; charset=UTF-8");
        HttpUtil.download(sysOss.getUrl(), response.getOutputStream(), false);
    }

    @Override
    public SysOssVo upload(MultipartFile file) {
        String originalfileName = file.getOriginalFilename();
        String suffix = StringUtils.substring(originalfileName, originalfileName.lastIndexOf("."), originalfileName.length());
        UploadResult uploadResult;
        try {
            uploadResult = ossClient.uploadSuffix(file.getBytes(), suffix, file.getContentType());
        } catch (IOException e) {
            throw new ServiceException(e.getMessage());
        }
        // 保存文件信息
        return buildResultEntity(originalfileName, suffix, ossClient.getConfigKey(), uploadResult);
    }

    @SneakyThrows
    @Override
    public SysOssVo upload(File file) {
        String originalfileName = file.getName();
        String suffix = StringUtils.substring(originalfileName, originalfileName.lastIndexOf("."), originalfileName.length());
        UploadResult uploadResult = ossClient.uploadSuffix(Files.readAllBytes(file.toPath()), suffix);
        // 保存文件信息
        return buildResultEntity(originalfileName, suffix, ossClient.getConfigKey(), uploadResult);
    }

    @SneakyThrows
    @Override
    public SysOssVo privateUpload(MultipartFile file) {
        String originalfileName = file.getOriginalFilename();
        String suffix = StringUtils.substring(originalfileName, originalfileName.lastIndexOf("."), originalfileName.length());
        UploadResult uploadResult = ossClient.privateUploadSuffix(file.getBytes(), suffix, file.getContentType());
        return buildResultEntity(originalfileName, suffix, ossClient.getConfigKey(), uploadResult);
    }

    @SneakyThrows
    @Override
    public SysOssVo privateUpload(File file) {
        String originalfileName = file.getName();
        String suffix = StringUtils.substring(originalfileName, originalfileName.lastIndexOf("."), originalfileName.length());
        UploadResult uploadResult = ossClient.privateUploadSuffix(Files.readAllBytes(file.toPath()), suffix, ContentTypeUtils.getContentType(suffix));
        // 保存文件信息
        return buildResultEntity(originalfileName, suffix, ossClient.getConfigKey(), uploadResult);
    }

    @Override
    public String genDownloadUrl(String fileKey) {
        if (StrUtil.isBlank(fileKey)) {
            throw new ServiceException("文件存储路径不能为空");
        }
        return ossClient.genDownloadUrl(fileKey);
    }

    private SysOssVo buildResultEntity(String originalfileName, String suffix, String configKey, UploadResult uploadResult) {
        SysOss oss = new SysOss();
        oss.setUrl(uploadResult.getUrl());
        oss.setFileSuffix(suffix);
        oss.setFileKey(uploadResult.getFileKey());
        oss.setFileName(uploadResult.getFilename());
        oss.setOriginalName(originalfileName);
        oss.setService(configKey);
        baseMapper.insert(oss);
        return MapstructUtils.convert(oss, SysOssVo.class);
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            // 做一些业务上的校验,判断是否需要校验
        }
        List<SysOss> list = baseMapper.selectBatchIds(ids);
        for (SysOss sysOss : list) {
            ossClient.delete(sysOss.getFileName());
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
