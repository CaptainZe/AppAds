package com.igg.common.core.domain;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.igg.common.core.constant.BaseConstant;
import com.igg.common.core.utils.JsonUtils;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class I18nMap extends LinkedHashMap<String, String> {
    public static String getTextDefaultEn(I18nMap tagI18nNames) {
        if(CollUtil.isEmpty(tagI18nNames)){
            return null;
        }
        if(tagI18nNames.containsKey(BaseConstant.APP_LANG_EN)){
            return tagI18nNames.get(BaseConstant.APP_LANG_EN);
        }
        if(tagI18nNames.containsKey(BaseConstant.APP_LANG_DEFAULT)){
            return tagI18nNames.get(BaseConstant.APP_LANG_DEFAULT);
        }
        return null;
    }

    public String getText(String... keys) {
        if (this.size() == 0) {
            return null;
        }
        for (String key : keys) {
            String value = get(key);
            if (StrUtil.isNotBlank(value)) {
                return value;
            }
        }
        return this.values().iterator().next();
    }

    public static I18nMap toI18n(String multilingualText) {
        if (StrUtil.isBlank(multilingualText)) {
            return null;
        }
        return JsonUtils.parseObject(multilingualText, I18nMap.class);
    }

    public static I18nMap reverseTo(String multilingualText) {
        return reverseTo(multilingualText,
                BaseConstant.MULTI_LANG_FIELD_NAME, BaseConstant.MULTI_TEXT_FIELD_NAME);
    }

    public static I18nMap reverseTo(String multilingualText, String langTag, String textTag) {
        try {
            I18nMap i18nMap = new I18nMap();
            Map<String, String> textMap = new HashMap<>();
            List<Map<String, String>> multiTextList = JsonUtils.parseObject(multilingualText, new TypeReference<List<Map<String, String>>>() {});
            for (Map<String, String> multiText : multiTextList) {
                if (multiText.get(langTag) == null || multiText.get(textTag) == null) {
                    continue;
                }
                textMap.put(multiText.get(langTag), multiText.get(textTag));
            }
            i18nMap.putAll(textMap);
            return i18nMap;
        } catch (Exception ignored) {
        }
        return null;
    }
}
