package com.igg.api.service.bizconfig;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.igg.common.core.constant.RedisConstant;
import com.igg.mybatis.domain.bizconfig.DomainBlacklist;
import com.igg.mybatis.mapper.bizconfig.DomainBlacklistMapper;
import com.igg.redis.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

/**
 * 域名黑名单读取：Redis List；admin 写后删 key
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class DomainBlacklistService extends ServiceImpl<DomainBlacklistMapper, DomainBlacklist>
    implements IService<DomainBlacklist> {

    public List<DomainBlacklist> queryAll() {
        List<DomainBlacklist> cached = RedisUtils.getCacheObject(RedisConstant.DOMAIN_BLACKLIST_LIST);
        if (cached != null) {
            return cached;
        }
        List<DomainBlacklist> list = list(Wrappers.<DomainBlacklist>lambdaQuery()
            .orderByDesc(DomainBlacklist::getId));
        if (list == null) {
            list = List.of();
        }
        RedisUtils.setCacheObject(RedisConstant.DOMAIN_BLACKLIST_LIST, list, Duration.ofSeconds(RedisConstant.DAY_EXPIRE));
        log.info("[domain-blacklist] 加载 size={}", list.size());
        return list;
    }

    public void refreshCache() {
        RedisUtils.deleteObject(RedisConstant.DOMAIN_BLACKLIST_LIST);
        log.info("[domain-blacklist] 刷新缓存");
    }
}
