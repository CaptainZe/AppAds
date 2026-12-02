package com.igg.admin.domain.vo.base;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.igg.excel.annotation.ExcelDictFormat;
import com.igg.excel.convert.ExcelDictConvert;
import com.igg.mybatis.domain.AppConfig;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * APP 参数配置视图
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = AppConfig.class)
public class AppConfigVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "主键ID")
    @Schema(name = "id", description = "主键ID")
    private Long id;

    @ExcelProperty(value = "分包逻辑ID")
    @Schema(name = "package_id", description = "分包逻辑ID")
    private String packageId;

    @ExcelProperty(value = "类型", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "front_or_back")
    @Schema(name = "type", description = "类型")
    private Integer type;

    @ExcelProperty(value = "参数配置属性标识")
    @Schema(name = "config_key", description = "参数配置属性标识")
    private String configKey;

    @ExcelProperty(value = "参数配置属性值")
    @Schema(name = "config_value", description = "参数配置属性值")
    private String configValue;

    @ExcelProperty(value = "参数配置说明")
    @Schema(name = "config_remark", description = "参数配置说明")
    private String configRemark;
}
