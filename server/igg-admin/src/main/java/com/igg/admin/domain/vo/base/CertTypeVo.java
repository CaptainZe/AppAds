package com.igg.admin.domain.vo.base;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;


/**
 * 凭证类型
 */
@Data
@ExcelIgnoreUnannotated
public class CertTypeVo {
    @ExcelProperty(value = "类型")
    @Schema(name = "type", description = "类型")
    private Integer type;
    @ExcelProperty(value = "标签")
    @Schema(name = "label", description = "标签")
    private String label;
}
