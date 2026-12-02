package com.igg.admin.domain.vo.ads;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 广告用户控制视图
 */
@Data
public class AdsUserControlVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "归属包")
    private String packageId;

    @Schema(description = "包+版本非广告标记集合人数上限")
    private Integer threshold;

    @Schema(description = "白名单 userId，| 分隔")
    private String testUserIds;

    @Schema(description = "测试后门 userId，| 分隔")
    private String forceUserIds;

    @Schema(description = "后门返回用户类型：0自然 1广告")
    private Integer forceUserType;

    @Schema(description = "测试设备 id，换行分隔；命中则 init 返回 dpForce=1")
    private String dpForceDeviceIds;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "更新时间")
    private Long updateTime;

    @Schema(description = "创建时间")
    private Long createTime;
}
