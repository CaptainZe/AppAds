package com.igg.admin.domain.vo.user;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.igg.excel.annotation.ExcelDictFormat;
import com.igg.excel.convert.ExcelDictConvert;
import com.igg.mybatis.domain.UserFeedback;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 用户反馈视图
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = UserFeedback.class)
public class UserFeedbackVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "ID")
    @Schema(name = "id", description = "主键")
    private Long id;

    @ExcelProperty(value = "用户ID")
    @Schema(name = "user_id", description = "用户ID")
    private Long userId;

    @ExcelProperty(value = "分包ID")
    @Schema(name = "package_id", description = "归属分包")
    private String packageId;

    @Schema(name = "package_name", description = "包名展示")
    private String packageName;

    @ExcelProperty(value = "反馈内容")
    @Schema(name = "content", description = "反馈内容")
    private String content;

    @ExcelProperty(value = "附件")
    @Schema(name = "files", description = "附件")
    private String files;

    @ExcelProperty(value = "邮箱")
    @Schema(name = "email", description = "邮箱")
    private String email;

    @ExcelProperty(value = "平台", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "client_os")
    @Schema(name = "platform", description = "平台")
    private Integer platform;

    @ExcelProperty(value = "版本号")
    @Schema(name = "app_version", description = "版本号")
    private Long appVersion;

    @ExcelProperty(value = "系统版本")
    @Schema(name = "os_version", description = "系统版本")
    private String osVersion;

    @ExcelProperty(value = "设备型号")
    @Schema(name = "device_model", description = "设备型号")
    private String deviceModel;

    @ExcelProperty(value = "IP")
    @Schema(name = "ip", description = "客户端IP")
    private String ip;

    @ExcelProperty(value = "语言")
    @Schema(name = "app_lang", description = "客户端语言")
    private String appLang;

    @ExcelProperty(value = "国家")
    @Schema(name = "country", description = "国家")
    private String country;

    @ExcelProperty(value = "反馈时间")
    @Schema(name = "create_time", description = "反馈时间(ms)")
    private Long createTime;
}
