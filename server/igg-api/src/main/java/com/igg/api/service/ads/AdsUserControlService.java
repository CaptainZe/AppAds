package com.igg.api.service.ads;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.enums.EnableStatusEnum;
import com.igg.mybatis.domain.ads.AdsUserControl;
import com.igg.mybatis.mapper.ads.AdsUserControlMapper;
import com.igg.redis.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 广告用户控制配置读取：Redis Map（key=packageId）；一包一条，无 ALL
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class AdsUserControlService extends ServiceImpl<AdsUserControlMapper, AdsUserControl>
    implements IService<AdsUserControl> {

    public AdsUserControl getEnabledByPackageId(String packageId) {
        if (StrUtil.isBlank(packageId)) {
            return null;
        }
        return loadEnabledMap().get(packageId.trim());
    }

    public List<AdsUserControl> listEnabled() {
        return new ArrayList<>(loadEnabledMap().values());
    }

    /**
     * 解析 | 分隔的 userId 列表（test_user_ids / force_user_ids）
     */
    public static Set<Long> parseUserIds(String raw) {
        if (StrUtil.isBlank(raw)) {
            return Collections.emptySet();
        }
        Set<Long> ids = new HashSet<>();
        for (String part : raw.split("\\|")) {
            if (StrUtil.isBlank(part)) {
                continue;
            }
            try {
                ids.add(Long.parseLong(part.trim()));
            } catch (NumberFormatException ignored) {
                // skip invalid
            }
        }
        return ids;
    }

    /**
     * 解析换行分隔的 deviceId 列表（dp_force_device_ids）
     */
    public static Set<String> parseDeviceIds(String raw) {
        if (StrUtil.isBlank(raw)) {
            return Collections.emptySet();
        }
        Set<String> ids = new HashSet<>();
        for (String part : raw.split("\\r?\\n")) {
            if (StrUtil.isBlank(part)) {
                continue;
            }
            ids.add(part.trim());
        }
        return ids;
    }

    /** @deprecated 使用 {@link #parseUserIds(String)} */
    @Deprecated
    public static Set<Long> parseTestUserIds(String raw) {
        return parseUserIds(raw);
    }

    public void refreshCache() {
        RedisUtils.deleteObject(RedisConstant.ADS_USER_CONTROL_MAP);
        log.info("[ads-user-control] 刷新缓存");
    }

    private Map<String, AdsUserControl> loadEnabledMap() {
        Map<String, AdsUserControl> cached = RedisUtils.getCacheObject(RedisConstant.ADS_USER_CONTROL_MAP);
        if (cached != null) {
            return cached;
        }
        List<AdsUserControl> list = list(Wrappers.<AdsUserControl>lambdaQuery()
            .eq(AdsUserControl::getStatus, EnableStatusEnum.ENABLE.getCode()));
        Map<String, AdsUserControl> map = new HashMap<>();
        if (list != null) {
            for (AdsUserControl item : list) {
                if (item != null && StrUtil.isNotBlank(item.getPackageId())) {
                    map.put(item.getPackageId().trim(), item);
                }
            }
        }
        RedisUtils.setCacheObject(RedisConstant.ADS_USER_CONTROL_MAP, map, Duration.ofSeconds(RedisConstant.DAY_EXPIRE));
        log.info("[ads-user-control] 加载 size={}", map.size());
        return map;
    }
}
