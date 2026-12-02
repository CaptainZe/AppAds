package com.igg.admin.common.enums;

import cn.hutool.core.collection.CollUtil;
import com.igg.admin.domain.vo.base.CertTypeVo;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.*;

@Getter
@AllArgsConstructor
public enum CertTypeEnum {
    OSS(1, "OSS"),
    PUSH(2, "推送"),
    ;

    private final Integer code;
    private final String message;

    public static Map<Integer, CertTypeEnum> enumMap;
    public static Map<Integer, CertTypeEnum> getEnumMap() {
        if (CollUtil.isNotEmpty(enumMap)) {
            return enumMap;
        }
        CertTypeEnum[] values = CertTypeEnum.values();
        Map<Integer, CertTypeEnum> map = new HashMap<>(values.length);
        for (CertTypeEnum value : values) {
            map.put(value.code, value);
        }
        enumMap = map;
        return enumMap;
    }

    public static Map<Integer, String> valueMap;
    public static Map<Integer, String> getValueMap() {
        if (CollUtil.isNotEmpty(valueMap)) {
            return valueMap;
        }
        CertTypeEnum[] values = CertTypeEnum.values();
        Map<Integer, String> map = new LinkedHashMap<>(values.length);
        for (CertTypeEnum value : values) {
            map.put(value.code, value.message);
        }
        valueMap = map;
        return valueMap;
    }

    public static List<CertTypeVo> typeVos;
    public static List<CertTypeVo> getTypeVos() {
        if (CollUtil.isNotEmpty(typeVos)) {
            return typeVos;
        }
        CertTypeEnum[] values = CertTypeEnum.values();
        typeVos = new ArrayList<>();
        for (CertTypeEnum value : values) {
            CertTypeVo CertTypeVo = new CertTypeVo();
            CertTypeVo.setType(value.code);
            CertTypeVo.setLabel(value.message);
            typeVos.add(CertTypeVo);
        }
        return typeVos;
    }
    public static String getMessage(Integer code) {
        return getValueMap().getOrDefault(code,"");
    }
}