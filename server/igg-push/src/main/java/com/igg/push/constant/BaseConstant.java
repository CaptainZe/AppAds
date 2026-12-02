package com.igg.push.constant;

/**
 * 全局常量配置
 */
public interface BaseConstant {
    int DEFAULT_LIMIT = 10;         //默认分页限制数量
    String DEFAULT_LANG = "en";     //默认展示语言
    String APP_LANG_DEFAULT = "default";     //默认展示标志
    String DEFAULT_COUNTRY = "CG";  //默认国家
    String COUNTRY_GLOBAL = "all";
    Integer ALLOCID_USER = 1;  //递增id记录之用户id
    String ZERO = "0";
    // 推送业务类型
    String PUSH_MSG_TRANSMISSION = "20000";  //透传唤醒推送
    String PUSH_MSG_NOTICE = "20001"; //后台普通推送
    String PUSH_MSG_EVENT = "20002"; //事件通知推送
    String PUSH_MSG_PAGE = "20003"; //指定页面跳转推送

    //推送通用字段
    String PUSH_COMMON_TYPE = "server_push_type"; //推送业务类型
    String PUSH_COMMON_SERVER_TIME = "server_push_timestamp"; //服务器时间13位时间戳

    String NOTICE_MESSAGE_KEY = "qrc_notice_message_list_v1";

    //1.FCM 2.APNS
    String MSG_CHANNEL_FCM = "FCM";
    String MSG_CHANNEL_APNS = "APNS";

    //是否立即发送
    int MSG_ISPW_NOT_NOW = 0;   // 异步队列推送
    int MSG_ISPW_NOW = 1;       // 立即推送

    //发送类型
    String MSG_PUSH_TYPE_SINGLE = "single";
    String MSG_PUSH_TYPE_MULTI = "multi";
    String MSG_PUSH_TYPE_TOPIC = "topic";

    //类型：通知notification 2.透传transmission
    String MSG_TYPE_NOTIFICATION = "notification";
    String MSG_TYPE_TRANSMISSION = "transmission";

    //1-广播，2-应用消息
    public static final String MSG_TYPE_TASK_OVER = "taskOver";

    /** 延迟告警/默认丢弃阈值（对齐 AVM 1 小时） */
    Long DELAY_TIME_ERROR = 3600 * 1000L;
    /** 硬丢弃阈值：超过则忽略 ignoreDelay 一律丢弃 */
    Long DELAY_TIME_HARD_DROP = 7200 * 1000L;
    /** 队列长度告警与过载保护阈值 */
    long QUEUE_LEN_WARN = 150_000L;
    /** 过载时每次丢弃条数 */
    int QUEUE_DROP_BATCH = 2000;
    Integer PUSH_COUNT_FOR_SLEEP = 2000; // 推送多少次进行线程睡眠
    Long PUSH_COST_WARN = 8L; // 推送处理耗时判断阀值
    String DEV_USER_INFO = "陈冰(18860130321)"; // 研发人员信息
}
