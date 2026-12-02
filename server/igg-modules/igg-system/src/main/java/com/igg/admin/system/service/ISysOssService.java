package com.igg.admin.system.service;

import com.igg.admin.system.domain.bo.SysOssBo;
import com.igg.admin.system.domain.vo.SysOssVo;
import com.igg.admin.system.domain.vo.ZipImageUploadResult;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.List;

/**
 * 文件上传 服务层
 *
 * @author lcy
 */
public interface ISysOssService {

    TableDataInfo<SysOssVo> queryPageList(SysOssBo sysOss, PageQuery pageQuery);

    List<SysOssVo> listByIds(Collection<Long> ossIds);

    SysOssVo getById(Long ossId);

    SysOssVo upload(MultipartFile file);

    SysOssVo upload(File file);

    /**
     * 上传私有文件到GCS。
     *
     * 私有文件不会通过公开URL直接暴露，后续需要配合加签下载地址访问，
     * 适用于用户敏感资源或仅允许短时下载的文件场景。
     */
    SysOssVo privateUpload(MultipartFile file);
    SysOssVo privateUpload(File file);

    /**
     * 根据私有文件存储路径生成短时有效的加签下载地址。
     *
     * 这里传入的是对象存储中的 fileKey，而不是数据库主键，
     * 这样调用方无需依赖数据库记录，也能按存储路径直接生成下载链接。
     */
    String genDownloadUrl(String fileKey);

    void download(Long ossId, HttpServletResponse response) throws IOException;

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    List<SysOssVo> queryList(SysOssBo bo);

    List<ZipImageUploadResult> uploadZip(MultipartFile file);
}
