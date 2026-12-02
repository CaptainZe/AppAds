package com.igg.mybatis.shard;

import java.util.function.Supplier;

/**
 * 用户分表上下文，仅在线程内生效。
 */
public final class UserTableContextHolder {

    private static final ThreadLocal<String> USER_TABLE_CONTEXT = new ThreadLocal<>();

    private UserTableContextHolder() {
    }

    public static String getTableName() {
        return USER_TABLE_CONTEXT.get();
    }

    public static void setTableName(String tableName) {
        USER_TABLE_CONTEXT.set(tableName);
    }

    public static void clear() {
        USER_TABLE_CONTEXT.remove();
    }

    public static <T> T executeInUserTable(Long userId, Supplier<T> action) {
        setTableName(UserTableShardHelper.tableNameByUserId(userId));
        try {
            return action.get();
        } finally {
            clear();
        }
    }
}
