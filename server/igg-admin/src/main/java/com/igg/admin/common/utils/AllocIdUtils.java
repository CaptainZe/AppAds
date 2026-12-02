package com.igg.admin.common.utils;

import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.enums.IdTypeEnum;
import com.igg.common.core.utils.EnvUtils;
import com.igg.common.core.utils.SpringUtils;
import com.igg.mybatis.domain.AllocId;
import com.igg.mybatis.mapper.AllocIdMapper;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RAtomicLong;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Component;

/**
 * ID分配
 */
@Slf4j
@Component
@DependsOn("redissonClient")
public class AllocIdUtils implements InitializingBean {

    /** 触发DB保存步长 */
    private static final int ALLOCID_STEP = 100;

    private static RedissonClient CLIENT;

    @Override
    public void afterPropertiesSet() throws Exception {
        CLIENT = SpringUtils.getBean("redisAllId");
    }

    private static Long initAllocId(int type) {
        RLock lock = CLIENT.getLock(String.format(RedisConstant.ALLOCID_BY_TYPE_INIT_LOCK_KEY, type));
        if (lock.tryLock()) {
            try {
                Long newId;
                AllocIdMapper allocIdMapper = SpringUtils.getBean(AllocIdMapper.class);
                AllocId allocId = allocIdMapper.findByType(type);
                if (allocId == null) {
                    // 初始化
                    newId = IdTypeEnum.getSequenceByType(type);
                    allocId = new AllocId();
                    allocId.setType(type);
                    allocId.setSequence(newId + ALLOCID_STEP);
                } else {
                    // 将DB的ID回填到Redis
                    newId = allocId.getSequence();
                    allocId.setSequence(newId + ALLOCID_STEP);
                }
                if (EnvUtils.isNotProd()) {
                    log.info("initAllocId allocIdSave type: {}, id: {}", allocId.getType(), allocId.getSequence());
                }
                allocIdMapper.insertOrUpdate(allocId);
                CLIENT.getAtomicLong(String.format(RedisConstant.ALLOCID_BY_TYPE_KEY, type)).set(newId);
                return newId;
            } finally {
                if (lock.isHeldByCurrentThread() && lock.isLocked()) {
                    lock.unlock();
                }
            }
        }
        return null;
    }

    private static long updateAllocId(int type, long newId) {
        AllocIdMapper allocIdMapper = SpringUtils.getBean(AllocIdMapper.class);
        if (allocIdMapper != null) {
            AllocId allocId = allocIdMapper.findByType(type);
            if (allocId == null) {
                allocId = new AllocId();
                allocId.setType(type);
                allocId.setSequence(newId + ALLOCID_STEP);
            } else if (allocId.getSequence() - ALLOCID_STEP > newId) {
                log.error("updateAllocId type:{}, 出现数据不一致, redis: {}, db: {}",
                        type, newId, allocId.getSequence());
                // 数据不一致容错
                newId = allocId.getSequence();
                allocId.setSequence(allocId.getSequence() + ALLOCID_STEP);
            } else {
                allocId.setSequence(newId + ALLOCID_STEP);
            }
            if (EnvUtils.isNotProd()) {
                log.info("updateAllocId allocIdSave type: {}, id: {}", allocId.getType(), allocId.getSequence());
            }
            allocIdMapper.insertOrUpdate(allocId);
        }
        return newId;
    }

    /**
     * 生成数据id
     */
    private static Long getNextId(int type) {
        String allocKey = String.format(RedisConstant.ALLOCID_BY_TYPE_KEY, type);
        RAtomicLong atomicLong = CLIENT.getAtomicLong(allocKey);
        if (!atomicLong.isExists()) {
            return initAllocId(type);
        }
        long newId = atomicLong.incrementAndGet();
        if (newId % ALLOCID_STEP == 0) {
            long ret = updateAllocId(type, newId);
            if (newId != ret) {
                newId = ret;
                atomicLong.set(newId);
            }
        }
        return newId;
    }

    /**
     * 获取当前ID
     */
    public static Long getCurrentId(int type) {
        RAtomicLong atomicLong = CLIENT.getAtomicLong(String.format(RedisConstant.ALLOCID_BY_TYPE_KEY, type));
        return atomicLong.isExists() ? atomicLong.get() : null;
    }

    public static Long getCurrentIdFromDB(int type) {
        AllocIdMapper allocIdMapper = SpringUtils.getBean(AllocIdMapper.class);
        if (allocIdMapper != null) {
            AllocId allocId = allocIdMapper.findByType(type);
            if (allocId != null) {
                return allocId.getSequence();
            }
        }
        return null;
    }

    /**
     * 检查
     */
    public static void checkAllocId(int type) {
        RAtomicLong atomicLong = CLIENT.getAtomicLong(String.format(RedisConstant.ALLOCID_BY_TYPE_KEY, type));
        if (!atomicLong.isExists()) {
            initAllocId(type);
            return;
        }
        long redisId = atomicLong.get();
        AllocIdMapper allocIdMapper = SpringUtils.getBean(AllocIdMapper.class);
        AllocId allocId = allocIdMapper.findByType(type);
        if (allocId == null) {
            allocId = new AllocId();
            allocId.setType(type);
            allocId.setSequence(redisId + ALLOCID_STEP);
            log.info("checkAllocId allocIdSave(初始化) type: {}, id: {}", allocId.getType(), allocId.getSequence());
            allocIdMapper.insert(allocId);
        } else {
            Long dbId = allocId.getSequence();
            if (dbId == null || dbId < redisId) {
                long updateId = redisId + ALLOCID_STEP;
                if (updateId % ALLOCID_STEP > 0) {
                    updateId = updateId - (updateId % ALLOCID_STEP) + ALLOCID_STEP;
                }
                allocId.setSequence(updateId);
                log.info("checkAllocId allocIdSave(数据异常) type: {}, id: {}", allocId.getType(), allocId.getSequence());
                allocIdMapper.insertOrUpdate(allocId);
            }
        }
    }

    /**
     * 设置指定ID
     */
    public static void setAllocId(int type, Long value) {
        AllocIdMapper allocIdMapper = SpringUtils.getBean(AllocIdMapper.class);
        RAtomicLong atomicLong = CLIENT.getAtomicLong(String.format(RedisConstant.ALLOCID_BY_TYPE_KEY, type));
        atomicLong.set(value);
        AllocId allocId = allocIdMapper.findByType(type);
        if (allocId == null) {
            allocId = new AllocId();
            allocId.setType(type);
            allocId.setSequence(value + ALLOCID_STEP);
        } else {
            allocId.setSequence(value + ALLOCID_STEP);
        }
        allocIdMapper.insertOrUpdate(allocId);
        log.info("setAllocId type:{}, value:{}", type, value);
    }

    public static Long genUserId() {
        return getNextId(IdTypeEnum.USER.getType());
    }

    /**
     * 按类型生成下一个 ID（业务侧传入自定义 type）
     */
    public static Long nextId(int type) {
        return getNextId(type);
    }
}
