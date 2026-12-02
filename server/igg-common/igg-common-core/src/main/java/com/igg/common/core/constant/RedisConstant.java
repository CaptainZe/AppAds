package com.igg.common.core.constant;

/**
 * 业务 redis key 定义（产品隔离依赖 yml {@code igg.key-prefix}，本接口只定义业务后缀模板）
 */
public interface RedisConstant {
    int HOUR_EXPIRE = 3600;
    int HALF_HOUR_EXPIRE = 1800;
    int DAY_EXPIRE = 86400;
    int MINITE_EXPIRE = 60;
    int FIVE_MINITE_EXPIRE = 300;
    int TEN_MINITE_EXPIRE = 600;
    int TEN_SECOND_EXPIRE = 10;
    int MONTH_EXPIRE = 2592000;

    String DATA_REPORT_QUEUE_KEY = "data_report_queue_key";

    String ALLOCID_BY_TYPE_KEY = "allocid_by_type_%d";
    String ALLOCID_BY_TYPE_INIT_LOCK_KEY = "allocid_by_type_%d_lock";

    int LOGIN_EXPIRE = 86400 * 7;
    String LOGIN_KEY = "login_%s_%s_%s";
    String DEVICE_KEY = "device_%s_%s";
    String USER_KEY = "user_%d";
    String PACKAGE_INFO_LIST = "package_list";
    String APP_PARAMS_ITEM = "app_params_%s";
    String APP_VERSION_LIST = "app_version_list";
    String APP_COPY_MAP = "app_copy_map";

    String FILE_UPLOAD_RECORD_KEY = "file_upload_record_v1_%s";
    String FILE_UPLOAD_GCS_TOKEN = "gcs_token_cache_key_v1";

    String CREATE_USER_LOCK = "lock_key_create_user_%s_%s";

    /** 启动时检测/创建 ES 索引的分布式锁（实际 key 会再拼 igg.key-prefix） */
    String INIT_ES_INDEX_LOCK_KEY = "init_es_index_lock";

    // ----------- push（api / push 共用，实际 key 会再拼 igg.key-prefix）-----------

    /** 无效推送 token 队列；格式 packageId|deviceId|uin|token */
    String INVALID_DEVICE_LIST_KEY = "invalidate_token_list";

    /** 清无效 token 用户防抖锁（拼接 userId） */
    String INVALID_USER_TOKEN_LOCK_KEY = "invalid_user_token_%d";

    /** 按包日统计：push_stat_{packageId}_{pushType}_{dayth} */
    String PUSH_STAT_KEY = "push_stat_%s_%s_%s";

    /** APNS 角标计数（拼 uin） */
    String APNS_BADGE_KEY = "apns_badge_%d";

    /** 小时统计 timeIdx = yyyyMMddHH（UTC） */
    String PUSH_FCM_SEND_COUNT_IDX = "push_fcm_send_count_idx_%s";
    String PUSH_FCM_FAILED_COUNT_IDX = "push_fcm_failed_count_idx_%s";
    String PUSH_FCM_ERROR_COUNT_IDX = "push_fcm_error_count_idx_%s";
    String PUSH_FCM_MULTI_SEND_COUNT_IDX = "push_fcm_multi_send_count_idx_%s";
    String PUSH_FCM_MULTI_SEND_COST_IDX = "push_fcm_multi_send_cost_idx_%s";
    String PUSH_APNS_SEND_COUNT_IDX = "push_apns_send_count_idx_%s";
    String PUSH_APNS_FAILED_COUNT_IDX = "push_apns_failed_count_idx_%s";
    String PUSH_APNS_ERROR_COUNT_IDX = "push_apns_error_count_idx_%s";
    String PUSH_APNS_SEND_COST_IDX = "push_apns_send_cost_idx_%s";
    /** 整点 IC 汇总防重锁（拼 timeIdx） */
    String PUSH_COUNT_MONITOR_LOCK = "push_count_monitor_lock_%s";

    String LOCK_KEY_IC_PUSH_DELAY_MESSAGE = "lock_key_ic_push_delay_msg";
    String LOCK_KEY_IC_PUSH_ERROR_MESSAGE = "lock_key_ic_push_error_msg";
    String LOCK_KEY_IC_PUSH_COST_MESSAGE = "lock_key_ic_push_cost_msg";
    String LOCK_KEY_IC_PUSH_QUEUE_LEN_MESSAGE = "lock_key_ic_push_queue_len_msg";

    /** 启用推送任务列表（biz_notice_conf status=启用） */
    String NOTICE_CONF_LIST = "notice_conf_list";
    /** 启用推送文案：key = packageId-type → List（含 packageId=0 通用包） */
    String NOTICE_CONTENT_MAP = "notice_content_map";
    /** 启用推送视频：key = packageId-type → List */
    String NOTICE_VIDEO_MAP = "notice_video_map";
    /** 启用用户队列配置：key = packageId → NoticeUserConf */
    String NOTICE_USER_CONF_MAP = "notice_user_conf_map";

    /** 当前用户队列指针：value = 实际 list key（拼 packageId） */
    String PUSH_USER_PKG_KEY = "push_user_pkg_%s";
    /** 待推用户 list：拼 packageId + 批次时间戳 */
    String PUSH_USER_QUEUE_KEY = "push_user_queue_%s_%s";
    /** 业务推送事件队列（NoticeEventVo） */
    String PUSH_NOTICE_EVENT_LIST = "push_notice_event_list";

    /** 扫 notice_conf 分布式锁 */
    String PUSH_NOTICE_CHECK_LOCK = "push_notice_check_lock";
    /** 刷用户队列分布式锁 */
    String PUSH_USER_QUEUE_CACHE_LOCK = "push_user_queue_cache_lock";
    /** 推送日统计分布式锁 */
    String PUSH_STATS_MONITOR_LOCK = "push_stats_monitor_lock";

    // ----------- ads 广告用户控制 / 防审核标记（api；实际 key 再拼 igg.key-prefix）-----------

    /** 启用中的广告用户控制配置：key = packageId → AdsUserControl */
    String ADS_USER_CONTROL_MAP = "ads_user_control_map";

    /** 整包非广告标记集合（不限人数）：拼 packageName */
    String ADS_MARKED_AS_NONE_PKG = "ads_marked_as_none_%s";

    /** 包+版本非广告标记集合（受 threshold）：拼 packageName + appVersion */
    String ADS_MARKED_AS_NONE_PKG_VER = "ads_marked_as_none_%s_%s";

    // ----------- biz-config 快捷书签 / 域名黑名单 / 用户历史（api；实际 key 再拼 igg.key-prefix）-----------

    /** 启用快捷书签：key = packageId → List&lt;ShortcutBookmark&gt; */
    String SHORTCUT_BOOKMARK_MAP = "shortcut_bookmark_map";
    /** 域名黑名单 List */
    String DOMAIN_BLACKLIST_LIST = "domain_blacklist_list";
    /** 用户搜索历史 zset：拼 userId */
    String USER_SEARCH_HISTORY_KEY = "user_search_history_%s";
    /** 用户快捷书签 zset：拼 userId */
    String USER_SHORTCUT_BOOKMARK_KEY = "user_shortcut_bookmark_%s";
    /** 客户端拉擦边推送缓存：拼 packageId, appLang, scene */
    String PUSH_EDGING_VIDEO_DATA_KEY = "push_edging_video_data_%s_%s_%s";
    /** 客户端拉热门推送缓存：拼 packageId, appLang, scene */
    String PUSH_HOT_VIDEO_DATA_KEY = "push_hot_video_data_%s_%s_%s";
}
