package com.igg.admin.common.annotion;

import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Excel 多语言列：{@code value} 为语言 dict_value；{@code group} 区分同一行多套文案（如 title/body）。
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface ExcelMultiField {

    /** 语言 key，对齐字典 app_multi_language.dict_value */
    String value() default "";

    /**
     * 文案分组：空=单套（文案管理）；title/body=推送文案标题/内容
     */
    String group() default "";
}
