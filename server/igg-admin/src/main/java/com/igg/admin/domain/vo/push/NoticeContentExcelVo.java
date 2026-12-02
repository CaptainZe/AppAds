package com.igg.admin.domain.vo.push;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.igg.admin.common.annotion.ExcelMultiField;
import com.igg.admin.common.utils.AppCopyExcelHelper;
import com.igg.excel.annotation.ExcelDictFormat;
import com.igg.excel.convert.ExcelDictConvert;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 推送文案 Excel：id 导出供更新；title/body 按语言拆列（对齐 app_multi_language）
 */
@Data
@ExcelIgnoreUnannotated
public class NoticeContentExcelVo {

    @ExcelProperty(value = "ID")
    @Schema(description = "主键ID，有且存在则更新")
    private Long id;

    @ExcelProperty(value = "归属包")
    private String packageId;

    @ExcelProperty(value = "类型", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "push_data_type")
    private Integer type;

    @ExcelProperty(value = "状态", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "notice_enable_status")
    private Integer status;

    @ExcelProperty(value = "图片URL")
    private String image;

    @ExcelMultiField(value = "default", group = AppCopyExcelHelper.GROUP_TITLE)
    @ExcelProperty(value = "标题-默认")
    private String titleDefault;

    @ExcelMultiField(value = "zh_CN", group = AppCopyExcelHelper.GROUP_TITLE)
    @ExcelProperty(value = "标题-中文")
    private String titleZhcn;

    @ExcelMultiField(value = "zh_TW", group = AppCopyExcelHelper.GROUP_TITLE)
    @ExcelProperty(value = "标题-中文繁体")
    private String titleZhtw;

    @ExcelMultiField(value = "en", group = AppCopyExcelHelper.GROUP_TITLE)
    @ExcelProperty(value = "标题-英文")
    private String titleEn;

    @ExcelMultiField(value = "arb", group = AppCopyExcelHelper.GROUP_TITLE)
    @ExcelProperty(value = "标题-阿拉伯文")
    private String titleArb;

    @ExcelMultiField(value = "bn", group = AppCopyExcelHelper.GROUP_TITLE)
    @ExcelProperty(value = "标题-孟加拉文")
    private String titleBn;

    @ExcelMultiField(value = "de", group = AppCopyExcelHelper.GROUP_TITLE)
    @ExcelProperty(value = "标题-德文")
    private String titleDe;

    @ExcelMultiField(value = "es", group = AppCopyExcelHelper.GROUP_TITLE)
    @ExcelProperty(value = "标题-西班牙文")
    private String titleEs;

    @ExcelMultiField(value = "fr", group = AppCopyExcelHelper.GROUP_TITLE)
    @ExcelProperty(value = "标题-法文")
    private String titleFr;

    @ExcelMultiField(value = "hi", group = AppCopyExcelHelper.GROUP_TITLE)
    @ExcelProperty(value = "标题-印地文")
    private String titleHi;

    @ExcelMultiField(value = "id", group = AppCopyExcelHelper.GROUP_TITLE)
    @ExcelProperty(value = "标题-印尼文")
    private String titleId;

    @ExcelMultiField(value = "it", group = AppCopyExcelHelper.GROUP_TITLE)
    @ExcelProperty(value = "标题-意大利文")
    private String titleIt;

    @ExcelMultiField(value = "jp", group = AppCopyExcelHelper.GROUP_TITLE)
    @ExcelProperty(value = "标题-日文")
    private String titleJp;

    @ExcelMultiField(value = "kr", group = AppCopyExcelHelper.GROUP_TITLE)
    @ExcelProperty(value = "标题-韩文")
    private String titleKr;

    @ExcelMultiField(value = "ms", group = AppCopyExcelHelper.GROUP_TITLE)
    @ExcelProperty(value = "标题-马来文")
    private String titleMs;

    @ExcelMultiField(value = "pl", group = AppCopyExcelHelper.GROUP_TITLE)
    @ExcelProperty(value = "标题-波兰文")
    private String titlePl;

    @ExcelMultiField(value = "pt", group = AppCopyExcelHelper.GROUP_TITLE)
    @ExcelProperty(value = "标题-葡萄牙文")
    private String titlePt;

    @ExcelMultiField(value = "pt_br", group = AppCopyExcelHelper.GROUP_TITLE)
    @ExcelProperty(value = "标题-巴西葡萄牙文")
    private String titlePtbr;

    @ExcelMultiField(value = "ro", group = AppCopyExcelHelper.GROUP_TITLE)
    @ExcelProperty(value = "标题-罗马尼亚文")
    private String titleRo;

    @ExcelMultiField(value = "ru", group = AppCopyExcelHelper.GROUP_TITLE)
    @ExcelProperty(value = "标题-俄文")
    private String titleRu;

    @ExcelMultiField(value = "ta", group = AppCopyExcelHelper.GROUP_TITLE)
    @ExcelProperty(value = "标题-泰米尔文")
    private String titleTa;

    @ExcelMultiField(value = "th", group = AppCopyExcelHelper.GROUP_TITLE)
    @ExcelProperty(value = "标题-泰文")
    private String titleTh;

    @ExcelMultiField(value = "tl", group = AppCopyExcelHelper.GROUP_TITLE)
    @ExcelProperty(value = "标题-菲律宾文")
    private String titleTl;

    @ExcelMultiField(value = "tr", group = AppCopyExcelHelper.GROUP_TITLE)
    @ExcelProperty(value = "标题-土耳其文")
    private String titleTr;

    @ExcelMultiField(value = "ur", group = AppCopyExcelHelper.GROUP_TITLE)
    @ExcelProperty(value = "标题-乌尔都文")
    private String titleUr;

    @ExcelMultiField(value = "vn", group = AppCopyExcelHelper.GROUP_TITLE)
    @ExcelProperty(value = "标题-越南文")
    private String titleVn;

    @ExcelMultiField(value = "default", group = AppCopyExcelHelper.GROUP_BODY)
    @ExcelProperty(value = "内容-默认")
    private String bodyDefault;

    @ExcelMultiField(value = "zh_CN", group = AppCopyExcelHelper.GROUP_BODY)
    @ExcelProperty(value = "内容-中文")
    private String bodyZhcn;

    @ExcelMultiField(value = "zh_TW", group = AppCopyExcelHelper.GROUP_BODY)
    @ExcelProperty(value = "内容-中文繁体")
    private String bodyZhtw;

    @ExcelMultiField(value = "en", group = AppCopyExcelHelper.GROUP_BODY)
    @ExcelProperty(value = "内容-英文")
    private String bodyEn;

    @ExcelMultiField(value = "arb", group = AppCopyExcelHelper.GROUP_BODY)
    @ExcelProperty(value = "内容-阿拉伯文")
    private String bodyArb;

    @ExcelMultiField(value = "bn", group = AppCopyExcelHelper.GROUP_BODY)
    @ExcelProperty(value = "内容-孟加拉文")
    private String bodyBn;

    @ExcelMultiField(value = "de", group = AppCopyExcelHelper.GROUP_BODY)
    @ExcelProperty(value = "内容-德文")
    private String bodyDe;

    @ExcelMultiField(value = "es", group = AppCopyExcelHelper.GROUP_BODY)
    @ExcelProperty(value = "内容-西班牙文")
    private String bodyEs;

    @ExcelMultiField(value = "fr", group = AppCopyExcelHelper.GROUP_BODY)
    @ExcelProperty(value = "内容-法文")
    private String bodyFr;

    @ExcelMultiField(value = "hi", group = AppCopyExcelHelper.GROUP_BODY)
    @ExcelProperty(value = "内容-印地文")
    private String bodyHi;

    @ExcelMultiField(value = "id", group = AppCopyExcelHelper.GROUP_BODY)
    @ExcelProperty(value = "内容-印尼文")
    private String bodyId;

    @ExcelMultiField(value = "it", group = AppCopyExcelHelper.GROUP_BODY)
    @ExcelProperty(value = "内容-意大利文")
    private String bodyIt;

    @ExcelMultiField(value = "jp", group = AppCopyExcelHelper.GROUP_BODY)
    @ExcelProperty(value = "内容-日文")
    private String bodyJp;

    @ExcelMultiField(value = "kr", group = AppCopyExcelHelper.GROUP_BODY)
    @ExcelProperty(value = "内容-韩文")
    private String bodyKr;

    @ExcelMultiField(value = "ms", group = AppCopyExcelHelper.GROUP_BODY)
    @ExcelProperty(value = "内容-马来文")
    private String bodyMs;

    @ExcelMultiField(value = "pl", group = AppCopyExcelHelper.GROUP_BODY)
    @ExcelProperty(value = "内容-波兰文")
    private String bodyPl;

    @ExcelMultiField(value = "pt", group = AppCopyExcelHelper.GROUP_BODY)
    @ExcelProperty(value = "内容-葡萄牙文")
    private String bodyPt;

    @ExcelMultiField(value = "pt_br", group = AppCopyExcelHelper.GROUP_BODY)
    @ExcelProperty(value = "内容-巴西葡萄牙文")
    private String bodyPtbr;

    @ExcelMultiField(value = "ro", group = AppCopyExcelHelper.GROUP_BODY)
    @ExcelProperty(value = "内容-罗马尼亚文")
    private String bodyRo;

    @ExcelMultiField(value = "ru", group = AppCopyExcelHelper.GROUP_BODY)
    @ExcelProperty(value = "内容-俄文")
    private String bodyRu;

    @ExcelMultiField(value = "ta", group = AppCopyExcelHelper.GROUP_BODY)
    @ExcelProperty(value = "内容-泰米尔文")
    private String bodyTa;

    @ExcelMultiField(value = "th", group = AppCopyExcelHelper.GROUP_BODY)
    @ExcelProperty(value = "内容-泰文")
    private String bodyTh;

    @ExcelMultiField(value = "tl", group = AppCopyExcelHelper.GROUP_BODY)
    @ExcelProperty(value = "内容-菲律宾文")
    private String bodyTl;

    @ExcelMultiField(value = "tr", group = AppCopyExcelHelper.GROUP_BODY)
    @ExcelProperty(value = "内容-土耳其文")
    private String bodyTr;

    @ExcelMultiField(value = "ur", group = AppCopyExcelHelper.GROUP_BODY)
    @ExcelProperty(value = "内容-乌尔都文")
    private String bodyUr;

    @ExcelMultiField(value = "vn", group = AppCopyExcelHelper.GROUP_BODY)
    @ExcelProperty(value = "内容-越南文")
    private String bodyVn;

    public String getTitleMultiField() {
        return AppCopyExcelHelper.getMultiFieldJson(this, AppCopyExcelHelper.GROUP_TITLE);
    }

    public void setTitleMultiField(String multiLangText) {
        AppCopyExcelHelper.setMultiFieldJson(this, AppCopyExcelHelper.GROUP_TITLE, multiLangText);
    }

    public String getBodyMultiField() {
        return AppCopyExcelHelper.getMultiFieldJson(this, AppCopyExcelHelper.GROUP_BODY);
    }

    public void setBodyMultiField(String multiLangText) {
        AppCopyExcelHelper.setMultiFieldJson(this, AppCopyExcelHelper.GROUP_BODY, multiLangText);
    }
}
