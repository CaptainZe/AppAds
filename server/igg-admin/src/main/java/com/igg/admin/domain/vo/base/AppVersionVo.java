package com.igg.admin.domain.vo.base;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.igg.excel.annotation.ExcelDictFormat;
import com.igg.excel.convert.ExcelDictConvert;
import com.igg.mybatis.domain.AppVersion;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * App 版本视图
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = AppVersion.class)
public class AppVersionVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    @ExcelProperty(value = "平台", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "client_os")
    @Schema(name = "os", description = "1-安卓 2-IOS 3-PC 4-MAC")
    private Integer os;

    @ExcelProperty(value = "内部版本号")
    @Schema(name = "version_id", description = "内部版本号")
    private Long versionId;

    @ExcelProperty(value = "外部版本号")
    @Schema(name = "client_version", description = "外部版本号")
    private String clientVersion;

    @ExcelProperty(value = "壳包名称")
    @Schema(name = "package_name", description = "壳包名称")
    private String packageName;

    @ExcelProperty(value = "生效起始版本")
    @Schema(name = "begin_version", description = "生效起始版本")
    private Long beginVersion;

    @ExcelProperty(value = "生效截止版本")
    @Schema(name = "end_version", description = "生效截止版本")
    private Long endVersion;

    @ExcelProperty(value = "生效时间")
    @Schema(name = "publish_time", description = "生效时间")
    private Long publishTime;

    @Schema(name = "title", description = "弹窗标题多语言json")
    private String title;

    @Schema(name = "download_url", description = "下载地址")
    private String downloadUrl;

    @Schema(name = "redirect_url", description = "重定向地址")
    private String redirectUrl;

    @Schema(name = "contents", description = "弹窗简介多语言json")
    private String contents;

    @ExcelProperty(value = "升级方式", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "force_update_type")
    @Schema(name = "force_update", description = "升级方式")
    private Integer forceUpdate;

    @ExcelProperty(value = "通知类型", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "remind_type")
    @Schema(name = "remind_type", description = "通知类型")
    private Integer remindType;

    @ExcelProperty(value = "更新方式", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "update_method")
    @Schema(name = "update_method", description = "更新方式")
    private Integer updateMethod;

    @ExcelProperty(value = "状态", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "logic_data_status")
    @Schema(name = "status", description = "状态")
    private Integer status;

    @ExcelProperty(value = "创建时间")
    @Schema(name = "create_time", description = "创建时间")
    private Long createTime;
}
