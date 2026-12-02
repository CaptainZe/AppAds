package com.igg.admin.domain.bo.push;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 推送任务编辑
 */
@Data
public class NoticeConfEditBo {

    @NotNull(message = "主键不能为空")
    @Schema(description = "主键ID")
    private Long id;

    @NotBlank(message = "归属包不能为空")
    @Schema(description = "归属包")
    private String packageId;

    @Schema(description = "最小版本号，0不限")
    private Long minVersion;

    @Schema(description = "最高版本号，0不限")
    private Long maxVersion;

    @NotNull(message = "触发时间槽位不能为空")
    @Min(value = 0, message = "触发时间槽位范围为 0～5")
    @Max(value = 5, message = "触发时间槽位范围为 0～5")
    @Schema(description = "触发时间槽位 0～5；落库为 [slot*600,(slot+1)*600) 随机秒")
    private Integer triggerTimeSlot;

    @NotNull(message = "状态不能为空")
    @Schema(description = "状态：1启用 0停用")
    private Integer status;

    @Schema(description = "发送间隔（毫秒）")
    private Integer sendInterval;

    @Schema(description = "推送数据类型：1热门视频/2擦边视频/3召回推送")
    private Integer pushDataType;

    @Schema(description = "推送方式")
    private Integer noticeType;

    @Schema(description = "指定小时列表（| 分隔）")
    private String assignHours;

    @Schema(description = "开始小时")
    private Integer beginHour;

    @Schema(description = "结束小时")
    private Integer endHour;
}
