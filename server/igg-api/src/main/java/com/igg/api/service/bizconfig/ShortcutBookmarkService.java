package com.igg.api.service.bizconfig;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.enums.push.NoticeEnableStatusEnum;
import com.igg.mybatis.domain.bizconfig.ShortcutBookmark;
import com.igg.mybatis.mapper.bizconfig.ShortcutBookmarkMapper;
import com.igg.redis.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统快捷书签读取：Redis Map（key=packageId）；admin 写后删 key
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class ShortcutBookmarkService extends ServiceImpl<ShortcutBookmarkMapper, ShortcutBookmark>
    implements IService<ShortcutBookmark> {

    public List<ShortcutBookmark> queryByPackageId(String packageId) {
        if (StrUtil.isBlank(packageId)) {
            return List.of();
        }
        Map<String, List<ShortcutBookmark>> map = loadMap();
        List<ShortcutBookmark> list = map.get(packageId.trim());
        return CollUtil.isEmpty(list) ? List.of() : list;
    }

    public void refreshCache() {
        RedisUtils.deleteObject(RedisConstant.SHORTCUT_BOOKMARK_MAP);
        log.info("[shortcut-bookmark] 刷新缓存");
    }

    private Map<String, List<ShortcutBookmark>> loadMap() {
        Map<String, List<ShortcutBookmark>> cached = RedisUtils.getCacheObject(RedisConstant.SHORTCUT_BOOKMARK_MAP);
        if (cached != null) {
            return cached;
        }
        List<ShortcutBookmark> list = list(Wrappers.<ShortcutBookmark>lambdaQuery()
            .eq(ShortcutBookmark::getStatus, NoticeEnableStatusEnum.ENABLE.getCode())
            .orderByAsc(ShortcutBookmark::getOrderNum)
            .orderByDesc(ShortcutBookmark::getId));
        Map<String, List<ShortcutBookmark>> map = new HashMap<>();
        if (list != null) {
            for (ShortcutBookmark item : list) {
                if (item == null || StrUtil.isBlank(item.getPackageId())) {
                    continue;
                }
                map.computeIfAbsent(item.getPackageId().trim(), k -> new ArrayList<>()).add(item);
            }
        }
        RedisUtils.setCacheObject(RedisConstant.SHORTCUT_BOOKMARK_MAP, map, Duration.ofSeconds(RedisConstant.DAY_EXPIRE));
        log.info("[shortcut-bookmark] 加载 size={}", map.size());
        return map;
    }
}
