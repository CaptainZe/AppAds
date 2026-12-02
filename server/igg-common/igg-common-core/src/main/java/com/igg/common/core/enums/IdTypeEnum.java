package com.igg.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * ID 生成器类型枚举（脚手架仅保留 USER，业务类型按需追加）
 */
@Getter
@AllArgsConstructor
public enum IdTypeEnum {
    USER(1, "用户", 100000L),
    ;

    private final Integer type;
    private final String message;
    private final Long sequence;

    /**
     * 获取对应 type 的 ID 生成起始值
     */
    public static Long getSequenceByType(Integer type) {
        for (IdTypeEnum idType : IdTypeEnum.values()) {
            if (idType.getType().equals(type)) {
                return idType.getSequence();
            }
        }
        return 100L;
    }
}