package com.igg.admin.domain.vo.base;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.igg.excel.annotation.ExcelDictFormat;
import com.igg.excel.convert.ExcelDictConvert;
import com.igg.mybatis.domain.AppCopy;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = AppCopy.class)
public class AppCopyVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "id")
    @Schema(name = "id", description = "主键ID")
    private Long id;

    @ExcelProperty(value = "类型", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "front_or_back")
    @Schema(name = "type", description = "类型，1-后端，2-前端")
    private Integer type;

    @ExcelProperty(value = "文案key")
    @Schema(name = "text_key", description = "文案key，唯一")
    private String textKey;

    @ExcelProperty(value = "文案多语言配置")
    @Schema(name = "text_content", description = "文案多语言配置")
    private String textContent;

    @ExcelProperty(value = "文案说明")
    @Schema(name = "description", description = "文案说明")
    private String description;

    @Schema(name = "create_time", description = "创建时间")
    private Long createTime;

    @Schema(name = "update_time", description = "更新时间")
    private Long updateTime;
}
