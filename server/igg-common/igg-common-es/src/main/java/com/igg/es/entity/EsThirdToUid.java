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
 * 第三方账号 → 用户 ES 映射（{@code kc_third2uid}）
 */
@Data
@Settings(shardsNum = 3)
@IndexName(value = Constants.PROJECT_PREFIX + "third2uid", aliasName = Constants.PROJECT_PREFIX + "third2uid_es")
public class EsThirdToUid {
    @IndexId(type = IdType.NONE)
    @IndexField(fieldType = FieldType.KEYWORD)
    private String id;
    @IndexField(fieldType = FieldType.KEYWORD)
    private String accountId;
    @IndexField(fieldType = FieldType.INTEGER)
    private Integer type;
    @IndexField(fieldType = FieldType.LONG)
    private Long userId;
    @IndexField(fieldType = FieldType.LONG)
    private Long createTime;
    @IndexField(fieldType = FieldType.INTEGER)
    private Integer appId;
}
