package com.igg.admin.domain.vo.push;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 推送用户队列配置视图
 */
@Data
public class NoticeUserConfVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "归属包")
    private String packageId;

    @Schema(description = "最小版本号")
    private Long minVersion;

    @Schema(description = "最大活跃天数")
    private Integer activeDays;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "更新时间")
    private Long updateTime;

    @Schema(description = "创建时间")
    private Long createTime;
}
