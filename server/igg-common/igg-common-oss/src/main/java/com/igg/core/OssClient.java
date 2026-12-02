package com.igg.core;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.storage.*;
import com.igg.common.core.constant.Constants;
import com.igg.common.core.enums.FileTypeEnum;
import com.igg.common.core.utils.SpringUtils;
import com.igg.config.properties.GoogleProperties;
import com.igg.entity.GcsTokenVo;
import com.igg.entity.UploadResult;
import com.igg.exception.OssException;
import com.igg.mybatis.domain.Cert;
import com.igg.mybatis.mapper.CertMapper;
import com.igg.redis.utils.ICMessageUtils;
import com.igg.utils.ContentTypeUtils;
import jakarta.annotation.PreDestroy;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * GCS上传支持
 */
@Slf4j
@Data
public class OssClient {
    private String configKey = "google";
    private static final int PRIVATE_DOWNLOAD_URL_EXPIRE_MINUTES = 10;
    private static final String OSS_CONFIG_KEY = "oss_config_key";
    private final GoogleProperties ossConfig;
    private static String BUCKET_NAME;
    private static String PRIVATE_BUCKET_NAME;
    // volatile 避免定时刷新线程与业务线程之间出现可见性问题
    private static volatile Storage STORAGE;
    private static volatile ServiceAccountCredentials CREDENTIALS;
    private static volatile Integer version = 0;
    private static final AtomicBoolean SCHEDULER_STARTED = new AtomicBoolean(false);
    private static final ScheduledExecutorService REFRESH_EXECUTOR = Executors.newSingleThreadScheduledExecutor(new OssRefreshThreadFactory());

    public OssClient(GoogleProperties googleProperties) {
        if (StrUtil.isBlank(googleProperties.getDefaultBucket())) {
            throw new OssException("请配置默认存储桶名称!");
        }
        this.ossConfig = googleProperties;
        BUCKET_NAME = googleProperties.getDefaultBucket();
        PRIVATE_BUCKET_NAME = googleProperties.getPrivateBucket();
        try {
            createOssClient();
            clientInit(Objects.isNull(ossConfig.getMinutes()) ? 60 : ossConfig.getMinutes());
        } catch (Exception e) {
            throw new OssException("配置错误! 请检查系统配置:[" + e.getMessage() + "]");
        }
    }

    public String getAgentDomain() {
        String domain = ossConfig.getAgentDomain();
        if (StrUtil.isNotBlank(domain)) {
            return domain;
        }
        return ossConfig.getStorageDomain() + "/" + ossConfig.getDefaultBucket();
    }

    private void clientInit(Integer minutes) {
        if (!SCHEDULER_STARTED.compareAndSet(false, true)) {
            return;
        }
        REFRESH_EXECUTOR.scheduleAtFixedRate(OssClient::createOssClient, minutes, minutes, TimeUnit.MINUTES);
    }

    private static void createOssClient() {
        CertMapper certMapper = SpringUtils.getBean(CertMapper.class);
        ICMessageUtils messageUtils = SpringUtils.getBean(ICMessageUtils.class);
        Cert cert = certMapper.selectOne(Wrappers.<Cert>lambdaQuery()
                .eq(Cert::getCertKey, OSS_CONFIG_KEY).last(Constants.LIMIT_ONE));
        if (Objects.isNull(cert)) {
            log.info("oss client cert not find, certKey:{}", OSS_CONFIG_KEY);
            messageUtils.asyncSendDefUserAndRoom("OSS 配置未找到，请及时处理");
            return;
        }
        if (STORAGE != null && Objects.equals(version, cert.getVersion())) {
            log.info("oss client version dont update");
            return;
        }
        if (StrUtil.isBlank(cert.getCertContent())) {
            log.info("oss client cert content is blank, certKey:{}", OSS_CONFIG_KEY);
            messageUtils.asyncSendDefUserAndRoom("OSS 配置 JSON 内容为空，请及时处理");
            return;
        }
        try (InputStream inputStream = new ByteArrayInputStream(cert.getCertContent().getBytes(StandardCharsets.UTF_8))) {
            ServiceAccountCredentials credentials = ServiceAccountCredentials.fromStream(inputStream);
            Storage storage = StorageOptions.newBuilder()
                    .setCredentials(credentials)
                    .build()
                    .getService();
            CREDENTIALS = credentials;
            STORAGE = storage;
            log.info("oss client create success,before version:{},after version:{}", version, cert.getVersion());
            version = cert.getVersion();
        } catch (Exception e) {
            log.error("createOssClient error, certKey:{}, version:{}", OSS_CONFIG_KEY, cert.getVersion(), e);
            messageUtils.asyncSendDefUserAndRoom("OSS 客户端创建失败，请及时排查配置");
        }
    }

    public String upload(byte[] data, String path, String contentType) {
        try {
            // Uniform bucket-level access: no object ACL; public read via bucket IAM
            BlobInfo blobInfo = BlobInfo.newBuilder(BUCKET_NAME, path)
                    .setContentType(contentType)
                    .build();
            Blob blob = STORAGE.create(blobInfo, data);
            if (StrUtil.isNotBlank(blob.getMediaLink())) {
                return ossConfig.getAgentDomain() + "/" + path;
            }
        } catch (Exception e) {
            log.error("upload error, fileSize:{}", data.length, e);
        }
        return null;
    }

    /**
     * 客户端直传 GCS 所需 OAuth access token
     */
    public GcsTokenVo getGcsToken() {
        if (CREDENTIALS == null) {
            throw new OssException("OSS 客户端未初始化");
        }
        try {
            GoogleCredentials scoped = CREDENTIALS.createScoped(List.of(
                    "https://www.googleapis.com/auth/devstorage.read_write",
                    "https://www.googleapis.com/auth/cloud-platform"
            ));
            scoped.refreshIfExpired();
            AccessToken accessToken = scoped.getAccessToken();
            if (accessToken == null || StrUtil.isBlank(accessToken.getTokenValue())) {
                throw new OssException("获取 GCS token 失败");
            }
            long expire = accessToken.getExpirationTime() == null
                    ? System.currentTimeMillis() + TimeUnit.HOURS.toMillis(1)
                    : accessToken.getExpirationTime().getTime();
            return GcsTokenVo.builder()
                    .token(accessToken.getTokenValue())
                    .expire(expire)
                    .build();
        } catch (OssException e) {
            throw e;
        } catch (Exception e) {
            log.error("getGcsToken error", e);
            throw new OssException("获取 GCS token 失败: " + e.getMessage());
        }
    }

    /**
     * 生成对象相对路径（不含 domain/bucket）
     */
    public String genUploadPath(String fileName, Integer fileType) {
        String suffix = "";
        if (StrUtil.isNotBlank(fileName) && fileName.contains(".")) {
            suffix = fileName.substring(fileName.lastIndexOf('.'));
        }
        String segment = FileTypeEnum.of(fileType).getPathSegment();
        String base = StrUtil.blankToDefault(ossConfig.getPath(), "common");
        return base + segment + DateUtil.today() + "/" + IdUtil.fastSimpleUUID() + suffix;
    }

    public String getDefaultBucket() {
        return ossConfig.getDefaultBucket();
    }

    public String generateStrictUploadUrl(String objectPath, String expectedContentType, int expirationMinutes) {
        try {
            BlobInfo blobInfo = BlobInfo.newBuilder(BUCKET_NAME, objectPath)
                    .setContentType(expectedContentType)
                    .build();
            return STORAGE.signUrl(
                    blobInfo,
                    expirationMinutes,
                    TimeUnit.MINUTES,
                    Storage.SignUrlOption.httpMethod(com.google.cloud.storage.HttpMethod.PUT),
                    Storage.SignUrlOption.withContentType(),
                    Storage.SignUrlOption.signWith(CREDENTIALS)
            ).toString();
        } catch (Exception e) {
            throw new RuntimeException("生成签名URL失败", e);
        }
    }

    /**
     * 服务端验证文件MD5、文件大小（在客户端通知上传成功后调用）
     * objectPath 不能以 / 开头, 例如:
     * CDN链接 https://xxx.com/a/b/c 那么 objectPath 就是 a/b/c
     * 回源地址 https://storage.googleapis.com/{bucket_name}/a/b/c 那么 objectPath 就是 a/b/c
     */
    public boolean verifyFile(String objectPath, String expectedMd5Hex, long expectedSize) {
        // 获取元数据不会下载内容
        Blob blob = STORAGE.get(BUCKET_NAME, objectPath);
        if (blob == null) {
            log.info("文件不存在: {}", objectPath);
            return false;
        }
        // GCS返回的md5Hash是Base64编码的，需要转换
        String gcsMd5Base64 = blob.getMd5();
        String gcsMd5Hex = bytesToHex(java.util.Base64.getDecoder().decode(gcsMd5Base64));
        if (!gcsMd5Hex.equalsIgnoreCase(expectedMd5Hex)) {
            return false;
        }
        return blob.getSize() == expectedSize;
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

    public static String genUserUploadKey(String suffix) {
        return "user/images/" + DateUtil.today() + "/" + IdUtil.fastSimpleUUID() + "." + suffix;
    }

    /** No-op under UBLA; public read is bucket IAM. */
    public boolean setPublic(String fileKey) {
        return STORAGE.get(BlobId.of(BUCKET_NAME, fileKey)) != null;
    }

    /**
     * 判断对象是否已存在
     */
    public boolean exists(String objectPath) {
        if (STORAGE == null || StrUtil.isBlank(objectPath)) {
            return false;
        }
        Blob blob = STORAGE.get(BUCKET_NAME, objectPath);
        return blob != null && blob.exists();
    }

    public void delete(String path) {
        boolean delete = STORAGE.delete(BlobId.of(BUCKET_NAME, path));
        if (!delete) {
            throw new OssException("删除文件失败，请检查配置信息");
        }
        log.info("删除文件成功: {}", path);
    }

    public UploadResult uploadSuffix(byte[] bytes, String suffix, String contentType) {
        String filename = getCommonPath(suffix);
        return UploadResult.builder().url(upload(bytes, filename, contentType))
                .fileKey(DigestUtil.md5Hex(bytes)).filename(filename).build();
    }

    public UploadResult uploadSuffix(byte[] bytes, String suffix) {
        String filename = getCommonPath(suffix);
        return UploadResult.builder()
                .url(upload(bytes, filename, ContentTypeUtils.getContentType(suffix)))
                .fileKey(DigestUtil.md5Hex(bytes))
                .filename(filename).build();
    }

    /**
     * 上传私有文件（不设公开 ACL，返回对象路径，后续加签短时访问）
     */
    public UploadResult privateUploadSuffix(byte[] bytes, String suffix, String contentType) {
        String filename = getPrivatePath(suffix);
        String fileKey = DigestUtil.md5Hex(bytes);
        try {
            BlobInfo blobInfo = BlobInfo.newBuilder(PRIVATE_BUCKET_NAME, filename)
                    .setContentType(contentType)
                    .build();
            STORAGE.create(blobInfo, bytes);
            return UploadResult.builder()
                    .url(filename)
                    .fileKey(fileKey)
                    .filename(filename)
                    .build();
        } catch (Exception e) {
            log.error("private upload error, fileSize:{}", bytes.length, e);
            throw new OssException("私有文件上传失败");
        }
    }

    /**
     * 根据私有文件存储路径生成短时有效下载地址。
     */
    public String genDownloadUrl(String fileKey) {
        try {
            BlobInfo blobInfo = BlobInfo.newBuilder(PRIVATE_BUCKET_NAME, fileKey).build();
            return STORAGE.signUrl(
                    blobInfo,
                    PRIVATE_DOWNLOAD_URL_EXPIRE_MINUTES,
                    TimeUnit.MINUTES,
                    Storage.SignUrlOption.httpMethod(HttpMethod.GET),
                    Storage.SignUrlOption.signWith(CREDENTIALS)
            ).toString();
        } catch (Exception e) {
            throw new OssException("生成私有文件下载地址失败");
        }
    }

    private String getPrivatePath(String suffix) {
        String fileName = "";
        return this.getCommonPath(fileName, suffix);
    }

    private String getCommonPath(String suffix) {
        String fileName = "";
        return this.getCommonPath(fileName, suffix);
    }

    private String getCommonPath(String fileName, String suffix) {
        String fileType = switch (suffix) {
            case ".png", ".jpg", ".gif", ".jpeg", ".webp" -> "/image/";
            case ".mp3", ".wav" -> "/voice/";
            case ".mp4", ".avi", ".mkv", ".mov", ".wmv", ".flv", ".m3u8" -> "/video/";
            case ".txt" -> "/text/";
            case ".apk" -> "/apk/";
            case ".html" -> "/html/";
            default -> "/normal/";
        };

        if (StrUtil.isNotBlank(fileName)) {
            return ossConfig.getPath() + fileType + DateUtil.today() + "/" + IdUtil.fastSimpleUUID() + "/" + fileName + suffix;
        } else {
            return ossConfig.getPath() + fileType + DateUtil.today() + "/" + IdUtil.fastSimpleUUID() + suffix;
        }
    }

    @PreDestroy
    public void destroy() {
        SCHEDULER_STARTED.set(false);
        REFRESH_EXECUTOR.shutdown();
    }

    private static class OssRefreshThreadFactory implements ThreadFactory {
        // 避免线程池反复创建不释放
        @Override
        public Thread newThread(Runnable r) {
            Thread thread = new Thread(r, "oss-client-refresh");
            thread.setDaemon(true);
            return thread;
        }
    }
}