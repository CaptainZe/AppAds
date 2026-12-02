package com.igg.api.service.push;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.igg.common.core.constant.BaseConstant;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.enums.push.NoticeEnableStatusEnum;
import com.igg.mybatis.domain.push.NoticeContent;
import com.igg.mybatis.mapper.push.NoticeContentMapper;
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
 * 推送文案读取：Redis Map（key=packageId-type）；本包无文案时回退 PACKAGE_ALL="0"
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class NoticeContentService extends ServiceImpl<NoticeContentMapper, NoticeContent> implements IService<NoticeContent> {

    public List<NoticeContent> queryList(String packageId, Integer type) {
        if (StrUtil.isBlank(packageId) || type == null) {
            return List.of();
        }
        Map<String, List<NoticeContent>> map = loadContentMap();
        List<NoticeContent> list = map.get(mapKey(packageId, type));
        if (CollUtil.isNotEmpty(list)) {
            return list;
        }
        if (!BaseConstant.PACKAGE_ALL.equals(packageId)) {
            list = map.get(mapKey(BaseConstant.PACKAGE_ALL, type));
            if (CollUtil.isNotEmpty(list)) {
                return list;
            }
        }
        return List.of();
    }

    public NoticeContent randomOne(String packageId, Integer type) {
        List<NoticeContent> list = queryList(packageId, type);
        if (CollUtil.isEmpty(list)) {
            return null;
        }
        return list.get(ThreadLocalRandom.current().nextInt(list.size()));
    }

    public void refreshCache() {
        RedisUtils.deleteObject(RedisConstant.NOTICE_CONTENT_MAP);
        log.info("[notice-content] 刷新缓存");
    }

    private Map<String, List<NoticeContent>> loadContentMap() {
        Map<String, List<NoticeContent>> cached = RedisUtils.getCacheObject(RedisConstant.NOTICE_CONTENT_MAP);
        if (cached != null) {
            return cached;
        }
        List<NoticeContent> list = list(Wrappers.<NoticeContent>lambdaQuery()
            .eq(NoticeContent::getStatus, NoticeEnableStatusEnum.ENABLE.getCode()));
        Map<String, List<NoticeContent>> map = new HashMap<>();
        if (list != null) {
            for (NoticeContent item : list) {
                if (item == null || StrUtil.isBlank(item.getPackageId()) || item.getType() == null) {
                    continue;
                }
                String key = mapKey(item.getPackageId().trim(), item.getType());
                map.computeIfAbsent(key, k -> new ArrayList<>()).add(item);
            }
        }
        RedisUtils.setCacheObject(RedisConstant.NOTICE_CONTENT_MAP, map, Duration.ofSeconds(RedisConstant.DAY_EXPIRE));
        log.info("[notice-content] 加载 size={}", map.size());
        return map;
    }

    private String mapKey(String packageId, Integer type) {
        return packageId + "-" + type;
    }
}
