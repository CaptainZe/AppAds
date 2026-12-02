package com.igg.api.service.push;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.enums.push.NoticeEnableStatusEnum;
import com.igg.mybatis.domain.push.NoticeVideo;
import com.igg.mybatis.mapper.push.NoticeVideoMapper;
import com.igg.redis.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 推送视频读取：Redis Map（key=packageId-type）；admin 写后删 key
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class NoticeVideoService extends ServiceImpl<NoticeVideoMapper, NoticeVideo> implements IService<NoticeVideo> {

    public List<NoticeVideo> queryList(String packageId, Integer type) {
        if (StrUtil.isBlank(packageId) || type == null) {
            return List.of();
        }
        Map<String, List<NoticeVideo>> map = loadVideoMap();
        List<NoticeVideo> list = map.get(mapKey(packageId, type));
        return CollUtil.isEmpty(list) ? List.of() : list;
    }

    public NoticeVideo randomOne(String packageId, Integer type) {
        List<NoticeVideo> list = queryList(packageId, type);
        if (CollUtil.isEmpty(list)) {
            return null;
        }
        return list.get(ThreadLocalRandom.current().nextInt(list.size()));
    }

    public void refreshCache() {
        RedisUtils.deleteObject(RedisConstant.NOTICE_VIDEO_MAP);
        log.info("[notice-video] 刷新缓存");
    }

    private Map<String, List<NoticeVideo>> loadVideoMap() {
        Map<String, List<NoticeVideo>> cached = RedisUtils.getCacheObject(RedisConstant.NOTICE_VIDEO_MAP);
        if (cached != null) {
            return cached;
        }
        List<NoticeVideo> list = list(Wrappers.<NoticeVideo>lambdaQuery()
            .eq(NoticeVideo::getStatus, NoticeEnableStatusEnum.ENABLE.getCode())
            .orderByAsc(NoticeVideo::getOrderNum)
            .orderByDesc(NoticeVideo::getId));
        Map<String, List<NoticeVideo>> map = new HashMap<>();
        if (list != null) {
            for (NoticeVideo item : list) {
                if (item == null || StrUtil.isBlank(item.getPackageId()) || item.getType() == null) {
                    continue;
                }
                String key = mapKey(item.getPackageId().trim(), item.getType());
                map.computeIfAbsent(key, k -> new ArrayList<>()).add(item);
            }
        }
        RedisUtils.setCacheObject(RedisConstant.NOTICE_VIDEO_MAP, map, Duration.ofSeconds(RedisConstant.DAY_EXPIRE));
        log.info("[notice-video] 加载 size={}", map.size());
        return map;
    }

    private String mapKey(String packageId, Integer type) {
        return packageId + "-" + type;
    }
}
