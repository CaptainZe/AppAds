package com.igg.admin.domain.vo.base;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.igg.mybatis.domain.AppParams;
import com.igg.mybatis.domain.dto.AppParamItem;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = AppParams.class)
public class AppParamsVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "id")
    @Schema(name = "id", description = "主键ID")
    private Long id;

    @ExcelProperty(value = "packageId")
    @Schema(name = "package_id", description = "归属分包")
    private String packageId;

    @Schema(name = "config", description = "配置内容JSON")
    private String config;

    @ExcelProperty(value = "operator")
    @Schema(name = "operator", description = "最后操作人")
    private String operator;

    @Schema(name = "create_time", description = "创建时间")
    private Long createTime;

    @Schema(name = "update_time", description = "更新时间")
    private Long updateTime;

    @Schema(description = "参数项列表")
    private List<AppParamItem> paramList;

    @Schema(description = "参数条数")
    private Integer keyCount;
}
