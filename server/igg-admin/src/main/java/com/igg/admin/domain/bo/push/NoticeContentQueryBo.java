package com.igg.admin.domain.bo.push;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * 推送文案查询
 */
@Data
public class NoticeContentQueryBo {

    @Schema(description = "归属包")
    private String packageId;

    @Schema(description = "类型：1热门视频/2擦边视频/3召回推送")
    private Integer type;

    @Schema(description = "状态：1启用 0停用")
    private Integer status;

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Map<String, Object> params = new HashMap<>();
}
