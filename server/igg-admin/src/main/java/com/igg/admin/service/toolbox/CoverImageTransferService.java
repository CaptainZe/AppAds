package com.igg.admin.service.toolbox;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.igg.core.OssClient;
import com.igg.utils.ContentTypeUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Locale;

/**
 * 封面：转存（原图上传本站）与压缩（下载后压图再上传）分开。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CoverImageTransferService {

    private static final int LANDSCAPE_W = 550;
    private static final int PORTRAIT_W = 315;
    private static final long COMPRESS_THRESHOLD = 20 * 1024L;

    private final OssClient ossClient;

    /**
     * 仅转存：下载原图原样上传 GCS，不压缩。
     */
    public String transferUpload(String sourceUrl) {
        if (StrUtil.isBlank(sourceUrl)) {
            return null;
        }
        try {
            byte[] raw = download(sourceUrl);
            if (raw == null) {
                return null;
            }
            String suffix = guessSuffix(sourceUrl, null);
            String contentType = ContentTypeUtils.getContentType(suffix);
            var result = ossClient.uploadSuffix(raw, suffix, contentType);
            return result == null ? null : result.getUrl();
        } catch (Exception e) {
            log.error("transferUpload fail url={}", sourceUrl, e);
            return null;
        }
    }

    /**
     * 仅压缩：从已有 URL 下载 → 压缩 → 上传；失败返回 null。
     */
    public String compressUpload(String sourceUrl) {
        if (StrUtil.isBlank(sourceUrl)) {
            return null;
        }
        try {
            byte[] raw = download(sourceUrl);
            if (raw == null) {
                return null;
            }
            String suffix = guessSuffix(sourceUrl, null);
            byte[] toUpload = raw;
            String contentType = ContentTypeUtils.getContentType(suffix);
            if (raw.length >= COMPRESS_THRESHOLD) {
                byte[] compressed = compress(raw);
                if (compressed != null && compressed.length > 0) {
                    toUpload = compressed;
                    suffix = ".jpg";
                    contentType = "image/jpeg";
                }
            }
            var result = ossClient.uploadSuffix(toUpload, suffix, contentType);
            return result == null ? null : result.getUrl();
        } catch (Exception e) {
            log.error("compressUpload fail url={}", sourceUrl, e);
            return null;
        }
    }

    private byte[] download(String sourceUrl) {
        HttpResponse resp = HttpRequest.get(sourceUrl).timeout(60_000).execute();
        if (!resp.isOk()) {
            log.warn("download cover fail status={} url={}", resp.getStatus(), sourceUrl);
            return null;
        }
        byte[] raw = resp.bodyBytes();
        if (raw == null || raw.length == 0) {
            return null;
        }
        return raw;
    }

    private static String guessSuffix(String url, String contentType) {
        String lower = url == null ? "" : url.toLowerCase(Locale.ROOT);
        if (lower.contains(".png")) {
            return ".png";
        }
        if (lower.contains(".webp")) {
            return ".webp";
        }
        if (lower.contains(".gif")) {
            return ".gif";
        }
        if (contentType != null && contentType.contains("png")) {
            return ".png";
        }
        return ".jpg";
    }

    private static byte[] compress(byte[] raw) {
        try {
            BufferedImage src = ImageIO.read(new ByteArrayInputStream(raw));
            if (src == null) {
                return null;
            }
            int w = src.getWidth();
            int h = src.getHeight();
            if (w <= 0 || h <= 0) {
                return null;
            }
            int targetW = w < h ? PORTRAIT_W : LANDSCAPE_W;
            int targetH;
            if (w < targetW) {
                targetW = w;
                targetH = h;
            } else {
                float ratio = (float) h / w;
                targetH = Math.max(1, (int) (ratio * targetW));
            }
            BufferedImage dest = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = dest.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(src, 0, 0, targetW, targetH, null);
            g.dispose();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(dest, "jpg", baos);
            return baos.toByteArray();
        } catch (Exception e) {
            log.warn("compress image fail", e);
            return null;
        }
    }
}
