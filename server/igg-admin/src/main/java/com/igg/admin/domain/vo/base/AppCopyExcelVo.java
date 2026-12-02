package com.igg.admin.domain.vo.base;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.igg.admin.common.annotion.ExcelMultiField;
import com.igg.admin.common.utils.AppCopyExcelHelper;
import com.igg.excel.annotation.ExcelDictFormat;
import com.igg.excel.convert.ExcelDictConvert;
import com.igg.mybatis.domain.AppCopy;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * APP 文案 Excel 导入导出
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = AppCopy.class)
public class AppCopyExcelVo {

    @ExcelIgnore
    @Schema(name = "id", description = "主键ID")
    private Long id;

    @ExcelProperty(value = "类型", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "front_or_back")
    @Schema(name = "type", description = "类型，1-后端，2-前端")
    private Integer type;

    @ExcelProperty(value = "文案key")
    @Schema(name = "text_key", description = "文案key，唯一")
    private String textKey;

    @ExcelProperty(value = "文案说明")
    @Schema(name = "description", description = "文案说明")
    private String description;

    @ExcelMultiField("default")
    @ExcelProperty(value = "默认")
    private String defaultKey;

    @ExcelMultiField("zh_CN")
    @ExcelProperty(value = "中文")
    private String zhcnKey;

    @ExcelMultiField("zh_TW")
    @ExcelProperty(value = "中文繁体")
    private String zhtwKey;

    @ExcelMultiField("en")
    @ExcelProperty(value = "英文")
    private String enKey;

    @ExcelMultiField("arb")
    @ExcelProperty(value = "阿拉伯文")
    private String arbKey;

    @ExcelMultiField("bn")
    @ExcelProperty(value = "孟加拉文")
    private String bnKey;

    @ExcelMultiField("de")
    @ExcelProperty(value = "德文")
    private String deKey;

    @ExcelMultiField("es")
    @ExcelProperty(value = "西班牙文")
    private String esKey;

    @ExcelMultiField("fr")
    @ExcelProperty(value = "法文")
    private String frKey;

    @ExcelMultiField("hi")
    @ExcelProperty(value = "印地文")
    private String hiKey;

    @ExcelMultiField("id")
    @ExcelProperty(value = "印尼文")
    private String idKey;

    @ExcelMultiField("it")
    @ExcelProperty(value = "意大利文")
    private String itKey;

    @ExcelMultiField("jp")
    @ExcelProperty(value = "日文")
    private String jpKey;

    @ExcelMultiField("kr")
    @ExcelProperty(value = "韩文")
    private String krKey;

    @ExcelMultiField("ms")
    @ExcelProperty(value = "马来文")
    private String msKey;

    @ExcelMultiField("pl")
    @ExcelProperty(value = "波兰文")
    private String plKey;

    @ExcelMultiField("pt")
    @ExcelProperty(value = "葡萄牙文")
    private String ptKey;

    @ExcelMultiField("pt_br")
    @ExcelProperty(value = "巴西葡萄牙文")
    private String ptbrKey;

    @ExcelMultiField("ro")
    @ExcelProperty(value = "罗马尼亚文")
    private String roKey;

    @ExcelMultiField("ru")
    @ExcelProperty(value = "俄文")
    private String ruKey;

    @ExcelMultiField("ta")
    @ExcelProperty(value = "泰米尔文")
    private String taKey;

    @ExcelMultiField("th")
    @ExcelProperty(value = "泰文")
    private String thKey;

    @ExcelMultiField("tl")
    @ExcelProperty(value = "菲律宾文")
    private String tlKey;

    @ExcelMultiField("tr")
    @ExcelProperty(value = "土耳其文")
    private String trKey;

    @ExcelMultiField("ur")
    @ExcelProperty(value = "乌尔都文")
    private String urKey;

    @ExcelMultiField("vn")
    @ExcelProperty(value = "越南文")
    private String vnKey;

    public String getMultiField() {
        return AppCopyExcelHelper.getMultiFieldJson(this, AppCopyExcelHelper.GROUP_DEFAULT);
    }

    public void setMultiField(String multiLangText) {
        AppCopyExcelHelper.setMultiFieldJson(this, AppCopyExcelHelper.GROUP_DEFAULT, multiLangText);
    }
}
