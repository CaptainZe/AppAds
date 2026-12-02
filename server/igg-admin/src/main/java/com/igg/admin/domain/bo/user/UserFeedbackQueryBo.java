package com.igg.admin.domain.bo.user;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户反馈查询
 */
@Data
public class UserFeedbackQueryBo {

    @Schema(name = "user_id", description = "用户ID")
    private Long userId;

    @Schema(name = "package_id", description = "归属分包")
    private String packageId;

    @Schema(name = "content", description = "反馈内容")
    private String content;

    @Schema(name = "platform", description = "平台")
    private Integer platform;

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Map<String, Object> params = new HashMap<>();
}
