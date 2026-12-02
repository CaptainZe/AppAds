package com.igg.mybatis.domain.push;

import com.baomidou.mybatisplus.annotation.TableName;
import com.igg.mybatis.core.domain.BizEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 推送用户队列配置 biz_notice_user_conf（一包一条；无 scene / VIP）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_notice_user_conf")
public class NoticeUserConf extends BizEntity {

    @Schema(description = "归属包（一包一条）")
    private String packageId;

    @Schema(description = "最小版本号，0不限")
    private Long minVersion;

    @Schema(description = "最大活跃天数（相对 biz_user.last_time），0不限")
    private Integer activeDays;

    @Schema(description = "状态：1启用 0停用")
    private Integer status;
}
