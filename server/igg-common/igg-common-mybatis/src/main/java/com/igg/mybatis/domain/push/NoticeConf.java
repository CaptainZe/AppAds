package com.igg.mybatis.domain.push;

import com.baomidou.mybatisplus.annotation.TableName;
import com.igg.mybatis.core.domain.BizEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 推送任务配置 biz_notice_conf
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_notice_conf")
public class NoticeConf extends BizEntity {

    @Schema(description = "归属包")
    private String packageId;

    @Schema(description = "起始版本(>=)，0不限")
    private Long minVersion;

    @Schema(description = "截止版本(<)，包小不包大，0不限")
    private Long maxVersion;

    @Schema(description = "触发时间（与调度窗口约定一致）")
    private Integer triggerTime;

    @Schema(description = "状态：1启用 0停用")
    private Integer status;

    @Schema(description = "发送间隔（毫秒）")
    private Integer sendInterval;

    @Schema(description = "推送数据类型：1热门视频/2擦边视频/3召回推送")
    private Integer pushDataType;

    @Schema(description = "推送方式：0通知 1透传")
    private Integer noticeType;

    @Schema(description = "指定小时列表（可选，| 分隔）")
    private String assignHours;

    @Schema(description = "开始小时")
    private Integer beginHour;

    @Schema(description = "结束小时")
    private Integer endHour;
}
