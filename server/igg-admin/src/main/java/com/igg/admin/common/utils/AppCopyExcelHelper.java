package com.igg.admin.common.utils;

import com.igg.admin.common.annotion.ExcelMultiField;
import com.igg.common.core.utils.JsonUtils;
import com.igg.common.core.utils.SpringUtils;
import com.igg.common.core.utils.StringUtils;
import com.igg.common.core.utils.ToolUtils;
import com.igg.mybatis.domain.DictData;
import com.igg.mybatis.service.DictDataService;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 多语言 Excel 列：以字典 app_multi_language 为准；支持 group（title/body 等）
 */
public final class AppCopyExcelHelper {

    public static final String DICT_TYPE = "app_multi_language";
    public static final String GROUP_DEFAULT = "";
    public static final String GROUP_TITLE = "title";
    public static final String GROUP_BODY = "body";

    private AppCopyExcelHelper() {
    }

    public static List<DictData> listMultiLanguages() {
        List<DictData> list = new ArrayList<>(SpringUtils.getBean(DictDataService.class).getDict(DICT_TYPE));
        list.sort(Comparator.comparing(d -> d.getDictSort() == null ? 0 : d.getDictSort()));
        return list;
    }

    public static Set<String> allowedLangKeys() {
        Set<String> keys = new LinkedHashSet<>();
        for (DictData item : listMultiLanguages()) {
            if (StringUtils.isNotBlank(item.getDictValue())) {
                keys.add(item.getDictValue());
            }
        }
        return keys;
    }

    /**
     * 将指定 group 的多语言列合成 JSON
     */
    public static String getMultiFieldJson(Object bean, String group) {
        if (bean == null) {
            return "{}";
        }
        String want = group == null ? GROUP_DEFAULT : group;
        Set<String> allowed = allowedLangKeys();
        Map<String, String> text = new LinkedHashMap<>();
        for (Field field : bean.getClass().getDeclaredFields()) {
            ExcelMultiField anno = field.getAnnotation(ExcelMultiField.class);
            if (anno == null || !groupMatch(anno, want) || !allowed.contains(anno.value())) {
                continue;
            }
            field.setAccessible(true);
            try {
                Object val = field.get(bean);
                if (val == null) {
                    continue;
                }
                String s = String.valueOf(val).trim();
                if (StringUtils.isBlank(s)) {
                    continue;
                }
                text.put(anno.value(), String.valueOf(val));
            } catch (IllegalAccessException ignored) {
                // skip
            }
        }
        return JsonUtils.toJsonString(text);
    }

    /**
     * 将多语言 JSON 拆到指定 group 的列
     */
    public static void setMultiFieldJson(Object bean, String group, String multiLangText) {
        if (bean == null) {
            return;
        }
        String want = group == null ? GROUP_DEFAULT : group;
        Set<String> allowed = allowedLangKeys();
        Map<String, String> text = ToolUtils.mutiLangText(multiLangText);
        for (Field field : bean.getClass().getDeclaredFields()) {
            ExcelMultiField anno = field.getAnnotation(ExcelMultiField.class);
            if (anno == null || !groupMatch(anno, want) || !allowed.contains(anno.value())) {
                continue;
            }
            field.setAccessible(true);
            try {
                field.set(bean, text.getOrDefault(anno.value(), ""));
            } catch (IllegalAccessException ignored) {
            }
        }
    }

    /**
     * 需从 Excel 排除的字段：有 @ExcelMultiField 但不在字典中的语言列
     */
    public static Set<String> excludeMultiLangFieldNames(Class<?> clazz) {
        Set<String> allowed = allowedLangKeys();
        Set<String> exclude = new HashSet<>();
        for (Field field : clazz.getDeclaredFields()) {
            ExcelMultiField anno = field.getAnnotation(ExcelMultiField.class);
            if (anno == null) {
                continue;
            }
            if (!allowed.contains(anno.value())) {
                exclude.add(field.getName());
            }
        }
        return exclude;
    }

    /**
     * 文案管理导出/模板：排除主键 id + 非字典语言列
     */
    public static Set<String> excludeExportFieldNames(Class<?> clazz) {
        Set<String> exclude = excludeMultiLangFieldNames(clazz);
        exclude.add("id");
        return exclude;
    }

    /**
     * 推送文案等：仅排除非字典语言列，保留 id
     */
    public static Set<String> excludeMultiLangOnly(Class<?> clazz) {
        return excludeMultiLangFieldNames(clazz);
    }

    private static boolean groupMatch(ExcelMultiField anno, String want) {
        String g = anno.group() == null ? GROUP_DEFAULT : anno.group();
        return g.equals(want);
    }
}
