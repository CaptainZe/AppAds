package com.igg.admin.domain.vo.push;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.igg.excel.annotation.ExcelDictFormat;
import com.igg.excel.convert.ExcelDictConvert;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 推送视频 Excel：id 导出供更新
 */
@Data
@ExcelIgnoreUnannotated
public class NoticeVideoExcelVo {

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

    @ExcelProperty(value = "封面URL")
    private String imageUrl;

    @ExcelProperty(value = "封面原图URL")
    private String orgImageUrl;

    @ExcelProperty(value = "视频URL")
    private String url;

    @ExcelProperty(value = "排序号")
    private Integer orderNum;
}
