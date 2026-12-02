package com.igg.admin.domain.vo.ads;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 广告非广告 Redis 标记概览
 */
@Data
public class AdsRedisMarkVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "配置主键")
    private Long id;

    @Schema(description = "归属包 ID")
    private String packageId;

    @Schema(description = "包名（Redis key 维度）")
    private String packageName;

    @Schema(description = "整包标记集合人数")
    private Long packageSize;

    @Schema(description = "包+版本标记集合列表")
    private List<VersionItem> versions = new ArrayList<>();

    @Data
    public static class VersionItem implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(description = "应用版本")
        private String appVersion;

        @Schema(description = "人数")
        private Long size;
    }
}
