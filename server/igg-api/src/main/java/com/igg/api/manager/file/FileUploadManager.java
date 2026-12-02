package com.igg.api.manager.file;

import cn.hutool.core.util.StrUtil;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.utils.ToolUtils;
import com.igg.entity.GcsTokenVo;
import com.igg.redis.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.Duration;

/**
 * 客户端上传记录 / GCS token 缓存
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FileUploadManager {

    @Resource(name = "redisCached")
    private RedissonClient redissonClient;

    public void saveUploadRecord(String fileKey, String path) {
        RBucket<String> bucket = redissonClient.getBucket(String.format(RedisConstant.FILE_UPLOAD_RECORD_KEY, fileKey));
        bucket.set(path, Duration.ofDays(7));
    }

    public String checkUploadRecord(String fileKey) {
        RBucket<String> bucket = redissonClient.getBucket(String.format(RedisConstant.FILE_UPLOAD_RECORD_KEY, fileKey));
        return bucket.get();
    }

    public GcsTokenVo getCachedGcsToken() {
        try {
            return RedisUtils.getCacheObject(RedisConstant.FILE_UPLOAD_GCS_TOKEN);
        } catch (Exception e) {
            log.error("getCachedGcsToken error", e);
            return null;
        }
    }

    public void cacheGcsToken(GcsTokenVo token) {
        if (token == null || token.getExpire() == null || token.getExpire() <= System.currentTimeMillis()) {
            return;
        }
        long cacheSeconds = (token.getExpire() - System.currentTimeMillis()) / 1000 - 600;
        if (cacheSeconds > 0) {
            RedisUtils.setCacheObject(RedisConstant.FILE_UPLOAD_GCS_TOKEN, token, Duration.ofSeconds(cacheSeconds));
        }
    }

    /**
     * ping 可达则写入 Redis；path 可为相对或绝对 URL
     */
    public boolean confirmUpload(String fileKey, String path, String domain) {
        if (StrUtil.hasBlank(fileKey, path)) {
            return false;
        }
        String pingUrl = path;
        if (!StrUtil.startWithIgnoreCase(path, "http")) {
            String d = StrUtil.removeSuffix(StrUtil.blankToDefault(domain, ""), "/");
            String p = StrUtil.removePrefix(path, "/");
            pingUrl = d + "/" + p;
        }
        if (!ToolUtils.ping(pingUrl)) {
            log.info("upload success ping fail, fileKey={}, path={}", fileKey, pingUrl);
            return false;
        }
        saveUploadRecord(fileKey, path);
        return true;
    }
}
