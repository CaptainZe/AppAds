package com.igg.api.runner;

import com.igg.common.core.constant.RedisConstant;
import com.igg.es.entity.DeviceToUidEntity;
import com.igg.es.entity.EsThirdToUid;
import com.igg.es.entity.UserEsEntity;
import com.igg.es.mapper.DeviceToUidMapper;
import com.igg.es.mapper.ThirdToUidEsMapper;
import com.igg.es.mapper.UserEsMapper;
import com.igg.es.utils.EsIndexTemplate;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 启动后检测并创建业务 ES 索引（不存在才建）；多实例用 Redis 锁只跑一次。
 */
@Slf4j
@Component
public class EsRunner implements ApplicationRunner {

    private static final long LOCK_WAIT_SECONDS = 0L;
    private static final long LOCK_LEASE_SECONDS = 60L;

    @Resource
    private RedissonClient redissonClient;

    @Override
    public void run(ApplicationArguments args) {
        RLock lock = redissonClient.getLock(RedisConstant.INIT_ES_INDEX_LOCK_KEY);
        boolean locked = false;
        try {
            locked = lock.tryLock(LOCK_WAIT_SECONDS, LOCK_LEASE_SECONDS, TimeUnit.SECONDS);
            if (!locked) {
                log.info("其他节点已经检测 es 索引");
                return;
            }
            log.info("检测 es 索引开始");
            EsIndexTemplate.createIndexIfNotExists(DeviceToUidMapper.class, DeviceToUidEntity.class);
            EsIndexTemplate.createIndexIfNotExists(ThirdToUidEsMapper.class, EsThirdToUid.class);
            EsIndexTemplate.createIndexIfNotExists(UserEsMapper.class, UserEsEntity.class);
            log.info("检测 es 索引结束");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("检测 es 索引获取锁被中断", e);
        } catch (Exception e) {
            log.error("检测/创建 es 索引失败", e);
        } finally {
            if (locked && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
