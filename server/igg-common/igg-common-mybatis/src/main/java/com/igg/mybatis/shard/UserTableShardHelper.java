package com.igg.mybatis.shard;

/**
 * 用户表分片路由辅助类。
 */
public final class UserTableShardHelper {

    private UserTableShardHelper() {
    }

    public static final String BASE_TABLE = "biz_user";
    public static final long SHARD_SIZE = 2_000_000L;

    public static String tableNameByUserId(Long userId) {
        if (userId == null || userId <= 0) {
            return BASE_TABLE;
        }
        long shardIndex = (userId - 1) / SHARD_SIZE;
        if (shardIndex <= 0) {
            return BASE_TABLE;
        }
        return BASE_TABLE + "_" + shardIndex;
    }

    public static String nextTableName(Long maxUserId) {
        if (maxUserId == null || maxUserId <= 0) {
            return BASE_TABLE + "_1";
        }
        long currentShardIndex = (maxUserId - 1) / SHARD_SIZE;
        return BASE_TABLE + "_" + (currentShardIndex + 1);
    }
}
