package com.igg.api.scheduler.base;

import com.igg.api.utils.AllocIdUtils;
import com.igg.common.core.enums.IdTypeEnum;
import com.igg.mybatis.shard.UserTableShardHelper;
import com.igg.redis.utils.ICMessageUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 用户分表预创建：按当前最大 userId 提前 CREATE 下一张 biz_user_N（LIKE 当前分表）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UserTableShardScheduler {

    private static final String PRECREATE_LOCK_KEY = "userShardTablePrecreateLock";

    private final RedissonClient redissonClient;
    private final JdbcTemplate jdbcTemplate;
    private final ICMessageUtils icMessageUtils;

    @Scheduled(cron = "${task.cron.user-table-shard-check:0 */30 * * * ?}")
    public void preCreateNextUserTable() {
        RLock lock = redissonClient.getLock(PRECREATE_LOCK_KEY);
        if (!lock.tryLock()) {
            log.info("user shard table precreate already running on another node");
            return;
        }
        log.info("start user shard table precreate");
        try {
            Long currentUserId = AllocIdUtils.getCurrentId(IdTypeEnum.USER.getType());
            if (currentUserId == null || currentUserId <= 0) {
                currentUserId = AllocIdUtils.getCurrentIdFromDB(IdTypeEnum.USER.getType());
            }
            if (currentUserId == null) {
                currentUserId = 0L;
            }

            String currentTable = UserTableShardHelper.tableNameByUserId(currentUserId);
            String nextTable = UserTableShardHelper.nextTableName(currentUserId);
            if (isTableExists(nextTable)) {
                log.info("next user shard table already exists: {}", nextTable);
                return;
            }
            if (!isTableExists(currentTable)) {
                log.error("current user shard table missing, skip precreate: {}", currentTable);
                return;
            }

            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS `" + nextTable + "` LIKE `" + currentTable + "`");
            log.info("user shard table precreate success, currentUserId={}, currentTable={}, nextTable={}",
                    currentUserId, currentTable, nextTable);
            icMessageUtils.asyncSendDefUserAndRoom(
                    "关键信息: 用户分表 [" + nextTable + "] 创建成功。"
                            + " currentUserId=" + currentUserId
                            + ", currentTable=" + currentTable);
        } catch (Exception e) {
            log.error("user shard table precreate failed", e);
            icMessageUtils.asyncSendDefUserAndRoom(
                    "严重错误告警: 用户分表预创建失败，请排查。 err=" + e.getMessage());
        } finally {
            if (lock.isHeldByCurrentThread() && lock.isLocked()) {
                lock.unlock();
            }
        }
    }

    private boolean isTableExists(String tableName) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.TABLES "
                        + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ?",
                Integer.class,
                tableName);
        return count != null && count > 0;
    }
}
