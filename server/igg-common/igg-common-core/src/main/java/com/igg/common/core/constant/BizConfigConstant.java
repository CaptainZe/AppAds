package com.igg.common.core.constant;

/**
 * 业务配置相关常量（对齐 app-vd BusinessConstant 裁剪）
 */
public interface BizConfigConstant {

    /** 用户搜索历史 Redis 快照条数上限 */
    long USER_SEARCH_HISTORY_STAY_MAX = 10L;

    /** 用户快捷书签 Redis 快照条数上限 */
    long USER_SHORTCUT_BOOKMARK_STAY_MAX = 10L;

    /** 用户搜索历史 TTL（天） */
    int USER_SEARCH_HISTORY_TTL_DAYS = 30;

    /** 用户快捷书签 TTL（天） */
    int USER_SHORTCUT_BOOKMARK_TTL_DAYS = 90;
}
