package com.igg.mybatis.domain.ads;

import com.baomidou.mybatisplus.annotation.TableName;
import com.igg.mybatis.core.domain.BizEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 广告用户判定控制 biz_ads_user_control（一包一条；不支持 ALL）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_ads_user_control")
public class AdsUserControl extends BizEntity {

    @Schema(description = "归属包（一包一条；不支持 ALL）")
    private String packageId;

    @Schema(description = "包+版本非广告标记集合人数上限；整包集合不限")
    private Integer threshold;

    @Schema(description = "白名单 userId，| 分隔；名单内不受非广告强制")
    private String testUserIds;

    @Schema(description = "测试后门 userId，| 分隔；命中则直接返回 forceUserType")
    private String forceUserIds;

    @Schema(description = "后门返回用户类型：0自然 1广告")
    private Integer forceUserType;

    @Schema(description = "测试设备 id，换行分隔；命中则 init 返回 dpForce=1")
    private String dpForceDeviceIds;

    @Schema(description = "状态：1启用 0停用")
    private Integer status;
}
