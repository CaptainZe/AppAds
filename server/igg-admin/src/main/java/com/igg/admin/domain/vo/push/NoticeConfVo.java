package com.igg.admin.domain.vo.push;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 推送任务视图
 */
@Data
public class NoticeConfVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "归属包")
    private String packageId;

    @Schema(description = "最小版本号")
    private Long minVersion;

    @Schema(description = "最高版本号")
    private Long maxVersion;

    @Schema(description = "触发时间（小时内秒，落库值）")
    private Integer triggerTime;

    @Schema(description = "触发时间槽位 0～5（由 triggerTime 回显）")
    private Integer triggerTimeSlot;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "发送间隔（毫秒）")
    private Integer sendInterval;

    @Schema(description = "推送数据类型")
    private Integer pushDataType;

    @Schema(description = "推送方式")
    private Integer noticeType;

    @Schema(description = "指定小时列表（| 分隔）")
    private String assignHours;

    @Schema(description = "开始小时")
    private Integer beginHour;

    @Schema(description = "结束小时")
    private Integer endHour;

    @Schema(description = "更新时间")
    private Long updateTime;

    @Schema(description = "创建时间")
    private Long createTime;
}
