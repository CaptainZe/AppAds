package com.igg.common.core.constant;

/**
 * 全局常量配置
 */
public interface BaseConstant {
    String APP_LANG_ZH = "zh_CN";
    String APP_LANG_EN = "en";
    String APP_LANG_DEFAULT = "default";
    String APP_LANG_ALL = "all";

    String COUNTRY_US = "US";
    String COUNTRY_ALL = "ALL";

    String PACKAGE_ALL = "0";

    String MULTI_LANG_FIELD_NAME = "lang";
    String MULTI_TEXT_FIELD_NAME = "text";
    String TOKEN = "token";
    String COUNT = "count";
    String COST = "cost";
    String MAX = "max";
    String FAIL = "fail";
    String NULL = "null";
    Integer ONE_PAGE_SIZE = 10;

    Long DAY_7 = 7 * 24 * 60 * 60 * 1000L;

    /** GCS 直链前缀（bucket 路径），与 google.storage.default-bucket 对齐 */
    String STORAGE_DOMAIN = "https://storage.googleapis.com/anlan-appads-gcs";
    /** CDN 域名，与 google.storage.agent-domain 对齐 */
    String CDN_DOMAIN = "https://static.anlan.ink";
}
