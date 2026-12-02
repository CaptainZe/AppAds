package com.igg.common.core.constant;

/**
 * 缓存组名称常量
 * <p>
 * key 格式为 cacheNames#ttl#maxIdleTime#maxSize
 */
public interface CacheNames {

    String SYS_CONFIG = "sys_config";

    String SYS_DICT = "sys_dict";

    String SYS_USER_NAME = "sys_user_name#30d";

    String SYS_NICKNAME = "sys_nickname#30d";

    String SYS_DEPT = "sys_dept#30d";

    String SYS_OSS = "sys_oss#30d";
}
