package com.igg.mybatis.domain.bizconfig;

import com.baomidou.mybatisplus.annotation.TableName;
import com.igg.mybatis.core.domain.BizEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 视频下载域名黑名单 biz_domain_blacklist（对标 vd 视频黑名单；无 type）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_domain_blacklist")
public class DomainBlacklist extends BizEntity {

    @Schema(description = "域名")
    private String domain;

    @Schema(description = "域名名称")
    private String name;
}
