package com.igg.redis.utils;

import cn.hutool.core.util.StrUtil;
import com.igg.common.core.constant.RedisConstant;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RSet;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

/**
 * 非广告（防审核）Redis Set 标记。用现有 {@link RedisUtils}。
 * <ul>
 *   <li>整包 key：不限人数</li>
 *   <li>包+版本 key：由调用方按 threshold 决定是否 sadd</li>
 * </ul>
 */
@Slf4j
@Component
public class AdsMarkRedisHelper {

    public String packageKey(String packageName) {
        return String.format(RedisConstant.ADS_MARKED_AS_NONE_PKG, normalize(packageName));
    }

    public String packageVersionKey(String packageName, String appVersion) {
        return String.format(RedisConstant.ADS_MARKED_AS_NONE_PKG_VER,
            normalize(packageName), normalize(appVersion));
    }

    /** 整包：无人数上限，直接 sadd */
    public void markPackage(String packageName, Long userId) {
        if (StrUtil.isBlank(packageName) || userId == null) {
            return;
        }
        try {
            RSet<String> set = RedisUtils.getClient().getSet(packageKey(packageName));
            set.add(String.valueOf(userId));
        } catch (Exception e) {
            log.error("[ads-mark] markPackage error packageName={} userId={}", packageName, userId, e);
        }
    }

    /**
     * 包+版本：仅当当前人数 &lt; threshold 时 sadd。
     *
     * @return true 表示本次写入成功
     */
    public boolean markPackageVersionIfUnderThreshold(String packageName, String appVersion,
                                                     Long userId, int threshold) {
        if (StrUtil.isBlank(packageName) || StrUtil.isBlank(appVersion) || userId == null || threshold <= 0) {
            return false;
        }
        try {
            RSet<String> set = RedisUtils.getClient().getSet(packageVersionKey(packageName, appVersion));
            long size = set.size();
            if (size >= threshold) {
                return false;
            }
            return set.add(String.valueOf(userId));
        } catch (Exception e) {
            log.error("[ads-mark] markPackageVersion error packageName={} appVersion={} userId={}",
                packageName, appVersion, userId, e);
            return false;
        }
    }

    public boolean isMarked(String packageName, String appVersion, Long userId) {
        if (userId == null) {
            return false;
        }
        String member = String.valueOf(userId);
        if (StrUtil.isNotBlank(packageName) && contains(packageKey(packageName), member)) {
            return true;
        }
        if (StrUtil.isNotBlank(packageName) && StrUtil.isNotBlank(appVersion)
            && contains(packageVersionKey(packageName, appVersion), member)) {
            return true;
        }
        return false;
    }

    public long packageSize(String packageName) {
        return sizeOf(packageKey(packageName));
    }

    public long packageVersionSize(String packageName, String appVersion) {
        return sizeOf(packageVersionKey(packageName, appVersion));
    }

    /**
     * 列出该包下「包+版本」标记集人数（不含整包 key）。
     */
    public List<VersionMark> listPackageVersionMarks(String packageName) {
        List<VersionMark> result = new ArrayList<>();
        if (StrUtil.isBlank(packageName)) {
            return result;
        }
        String pkg = normalize(packageName);
        String logicalPrefix = "ads_marked_as_none_" + pkg + "_";
        String pattern = logicalPrefix + "*";
        try {
            Collection<String> keys = RedisUtils.keys(pattern);
            if (keys == null || keys.isEmpty()) {
                return result;
            }
            for (String key : keys) {
                if (StrUtil.isBlank(key)) {
                    continue;
                }
                int idx = key.indexOf(logicalPrefix);
                if (idx < 0) {
                    continue;
                }
                String appVersion = key.substring(idx + logicalPrefix.length());
                if (StrUtil.isBlank(appVersion)) {
                    continue;
                }
                result.add(new VersionMark(appVersion, packageVersionSize(pkg, appVersion)));
            }
            result.sort(Comparator.comparing(VersionMark::appVersion));
        } catch (Exception e) {
            log.error("[ads-mark] listPackageVersionMarks error packageName={}", packageName, e);
        }
        return result;
    }

    public void clearPackage(String packageName) {
        deleteKey(packageKey(packageName));
    }

    public void clearPackageVersion(String packageName, String appVersion) {
        deleteKey(packageVersionKey(packageName, appVersion));
    }

    private static boolean contains(String key, String member) {
        try {
            return RedisUtils.getClient().<String>getSet(key).contains(member);
        } catch (Exception e) {
            log.error("[ads-mark] contains error key={}", key, e);
            return false;
        }
    }

    private static long sizeOf(String key) {
        try {
            return RedisUtils.getClient().getSet(key).size();
        } catch (Exception e) {
            log.error("[ads-mark] size error key={}", key, e);
            return 0L;
        }
    }

    private static void deleteKey(String key) {
        try {
            RedisUtils.getClient().getSet(key).delete();
        } catch (Exception e) {
            log.error("[ads-mark] delete error key={}", key, e);
        }
    }

    private static String normalize(String s) {
        return s == null ? "" : s.trim();
    }

    /** 包+版本标记集摘要 */
    public record VersionMark(String appVersion, long size) {
    }
}
