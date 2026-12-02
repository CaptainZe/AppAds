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
 * 设备 → 用户 ES 映射（{@code kc_device2uid}）
 */
@Data
@Settings(shardsNum = 6)
@IndexName(value = Constants.PROJECT_PREFIX + "device2uid", aliasName = Constants.PROJECT_PREFIX + "device2uid_es")
public class DeviceToUidEntity {
    @IndexId(type = IdType.NONE)
    @IndexField(fieldType = FieldType.KEYWORD)
    private String id;
    @IndexField(fieldType = FieldType.KEYWORD)
    private String deviceId;
    @IndexField(fieldType = FieldType.LONG)
    private Long userId;
    @IndexField(fieldType = FieldType.INTEGER)
    private Integer appId;
    @IndexField(fieldType = FieldType.LONG)
    private Long createTime;
}
