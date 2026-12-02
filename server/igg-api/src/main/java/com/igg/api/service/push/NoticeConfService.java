package com.igg.api.service.push;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.enums.push.NoticeEnableStatusEnum;
import com.igg.mybatis.domain.push.NoticeConf;
import com.igg.mybatis.mapper.push.NoticeConfMapper;
import com.igg.redis.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 推送任务读取：Redis 缓存启用列表（admin 写后删 key）
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class NoticeConfService extends ServiceImpl<NoticeConfMapper, NoticeConf> implements IService<NoticeConf> {

    public List<NoticeConf> listEnabled() {
        return listCached();
    }

    /**
     * 按 trigger_time 半开窗口 [min, max) 捞启用任务，按 trigger_time 升序
     */
    public List<NoticeConf> queryByTriggerWindow(int minTriggerTime, int maxTriggerTime) {
        List<NoticeConf> list = listCached();
        if (CollUtil.isEmpty(list)) {
            return List.of();
        }
        return list.stream()
            .filter(c -> c.getTriggerTime() != null
                && c.getTriggerTime() >= minTriggerTime
                && c.getTriggerTime() < maxTriggerTime)
            .sorted(Comparator.comparingInt(NoticeConf::getTriggerTime))
            .collect(Collectors.toList());
    }

    /**
     * 版本窗 [min, max)：0 表示该侧不限
     */
    public boolean matchVersion(NoticeConf conf, Long version) {
        if (conf == null || version == null) {
            return false;
        }
        Long min = conf.getMinVersion();
        Long max = conf.getMaxVersion();
        if (min != null && min > 0 && version < min) {
            return false;
        }
        if (max != null && max > 0 && version >= max) {
            return false;
        }
        return true;
    }

    public void refreshCache() {
        RedisUtils.deleteObject(RedisConstant.NOTICE_CONF_LIST);
        log.info("[notice-conf] 刷新缓存");
    }

    private List<NoticeConf> listCached() {
        List<NoticeConf> cached = RedisUtils.getCacheObject(RedisConstant.NOTICE_CONF_LIST);
        if (cached != null) {
            return cached;
        }
        List<NoticeConf> list = list(Wrappers.<NoticeConf>lambdaQuery()
            .eq(NoticeConf::getStatus, NoticeEnableStatusEnum.ENABLE.getCode()));
        List<NoticeConf> toCache = list != null ? list : new ArrayList<>();
        RedisUtils.setCacheObject(RedisConstant.NOTICE_CONF_LIST, toCache, Duration.ofSeconds(RedisConstant.DAY_EXPIRE));
        log.info("[notice-conf] 加载 size={}", toCache.size());
        return toCache;
    }
}
