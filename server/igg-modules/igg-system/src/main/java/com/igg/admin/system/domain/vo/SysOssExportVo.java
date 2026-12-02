package com.igg.admin.system.domain.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

/**
 * OSS对象存储视图对象 sys_oss
 *
 * @author lcy
 */
@Data
@ContentRowHeight(60)
@AutoMapper(target = SysOssVo.class)
public class SysOssExportVo {
    @ExcelProperty(value = "地址")
    private String url;
    @ColumnWidth(10)
    @ExcelProperty(value = "图片")
    private byte[] image;
}