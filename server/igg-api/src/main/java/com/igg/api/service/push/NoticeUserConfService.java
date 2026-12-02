package com.igg.api.service.push;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.enums.push.NoticeEnableStatusEnum;
import com.igg.mybatis.domain.push.NoticeUserConf;
import com.igg.mybatis.mapper.push.NoticeUserConfMapper;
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
 * 推送用户队列配置读取：Redis Map（key=packageId）；一包一条
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class NoticeUserConfService extends ServiceImpl<NoticeUserConfMapper, NoticeUserConf> implements IService<NoticeUserConf> {

    public List<NoticeUserConf> listEnabled() {
        return new ArrayList<>(loadUserConfMap().values());
    }

    public NoticeUserConf getByPackageId(String packageId) {
        if (StrUtil.isBlank(packageId)) {
            return null;
        }
        return loadUserConfMap().get(packageId.trim());
    }

    /**
     * 起始版本：0 表示不限
     */
    public boolean matchMinVersion(NoticeUserConf conf, Long version) {
        if (conf == null || version == null) {
            return false;
        }
        Long min = conf.getMinVersion();
        return min == null || min <= 0 || version >= min;
    }

    public void refreshCache() {
        RedisUtils.deleteObject(RedisConstant.NOTICE_USER_CONF_MAP);
        log.info("[notice-user-conf] 刷新缓存");
    }

    private Map<String, NoticeUserConf> loadUserConfMap() {
        Map<String, NoticeUserConf> cached = RedisUtils.getCacheObject(RedisConstant.NOTICE_USER_CONF_MAP);
        if (cached != null) {
            return cached;
        }
        List<NoticeUserConf> list = list(Wrappers.<NoticeUserConf>lambdaQuery()
            .eq(NoticeUserConf::getStatus, NoticeEnableStatusEnum.ENABLE.getCode()));
        Map<String, NoticeUserConf> map = new HashMap<>();
        if (list != null) {
            for (NoticeUserConf item : list) {
                if (item != null && StrUtil.isNotBlank(item.getPackageId())) {
                    map.put(item.getPackageId().trim(), item);
                }
            }
        }
        RedisUtils.setCacheObject(RedisConstant.NOTICE_USER_CONF_MAP, map, Duration.ofSeconds(RedisConstant.DAY_EXPIRE));
        log.info("[notice-user-conf] 加载 size={}", map.size());
        return map;
    }
}
