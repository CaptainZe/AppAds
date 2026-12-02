package com.igg.es.entity;

import com.igg.common.core.constant.Constants;
import lombok.Data;
import org.dromara.easyes.annotation.IndexField;
import org.dromara.easyes.annotation.IndexId;
import org.dromara.easyes.annotation.IndexName;
import org.dromara.easyes.annotation.Settings;
import org.dromara.easyes.annotation.rely.FieldType;
import org.dromara.easyes.annotation.rely.IdType;

/**
 * 用户 ES（对齐 biz_user；另含检索辅助字段 packageId/haveToken/location）
 */
@Data
@Settings(shardsNum = 6)
@IndexName(value = Constants.PROJECT_PREFIX + "user_v1", aliasName = Constants.PROJECT_PREFIX + "user_v1_es")
public class UserEsEntity {

    @IndexId(type = IdType.CUSTOMIZE)
    @IndexField(fieldType = FieldType.KEYWORD)
    private String id;

    @IndexField(fieldType = FieldType.INTEGER)
    private Integer userType;

    @IndexField(fieldType = FieldType.INTEGER)
    private Integer accountType;

    @IndexField(fieldType = FieldType.KEYWORD)
    private String deviceId;

    @IndexField(fieldType = FieldType.KEYWORD)
    private String packageName;

    /** 逻辑包 ID，检索辅助 */
    @IndexField(fieldType = FieldType.KEYWORD)
    private String packageId;

    @IndexField(fieldType = FieldType.INTEGER)
    private Integer platform;

    @IndexField(fieldType = FieldType.KEYWORD)
    private String joinIp;

    @IndexField(fieldType = FieldType.KEYWORD)
    private String lastIp;

    @IndexField(fieldType = FieldType.KEYWORD)
    private String joinCountry;

    @IndexField(fieldType = FieldType.KEYWORD)
    private String lastCountry;

    @IndexField(fieldType = FieldType.KEYWORD)
    private String city;

    /** 秒或毫秒，与写入侧约定：API 写入毫秒 */
    @IndexField(fieldType = FieldType.LONG)
    private Long joinTime;

    @IndexField(fieldType = FieldType.LONG)
    private Long lastTime;

    @IndexField(fieldType = FieldType.KEYWORD)
    private String appLang;

    @IndexField(fieldType = FieldType.KEYWORD)
    private String sysLang;

    @IndexField(fieldType = FieldType.KEYWORD)
    private String appVersion;

    @IndexField(fieldType = FieldType.KEYWORD)
    private String sysVersion;

    @IndexField(fieldType = FieldType.KEYWORD)
    private String versionName;

    @IndexField(fieldType = FieldType.KEYWORD)
    private String deviceModel;

    @IndexField(fieldType = FieldType.KEYWORD)
    private String channel;

    @IndexField(fieldType = FieldType.KEYWORD)
    private String guid;

    @IndexField(fieldType = FieldType.KEYWORD)
    private String lat;

    @IndexField(fieldType = FieldType.KEYWORD)
    private String lon;

    @IndexField(fieldType = FieldType.GEO_POINT)
    private String location;

    @IndexField(fieldType = FieldType.KEYWORD)
    private String timeZone;

    @IndexField(fieldType = FieldType.KEYWORD)
    private String fcmToken;

    @IndexField(fieldType = FieldType.KEYWORD)
    private String accountId;

    /** 是否有 fcmToken：0/1 */
    @IndexField(fieldType = FieldType.INTEGER)
    private Integer haveToken;
}
