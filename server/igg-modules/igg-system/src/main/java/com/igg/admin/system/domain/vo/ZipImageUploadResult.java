package com.igg.admin.system.domain.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ZIP解压上传结果实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZipImageUploadResult {
    /**
     * 原图片文件名
     */
    @ExcelProperty(value = "文件名")
    private String originalFileName;
    
    /**
     * OSS上传后的访问地址
     */
    @ExcelProperty(value = "url")
    private String ossUrl;
    
    /**
     * 是否上传成功
     */
    @ExcelProperty(value = "成功")
    private boolean success;
    
    /**
     * 失败原因（如果有）
     */
    @ExcelProperty(value = "失败原因")
    private String errorMsg;
}