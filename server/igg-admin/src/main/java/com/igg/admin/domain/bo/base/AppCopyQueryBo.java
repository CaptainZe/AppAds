package com.igg.admin.domain.bo.base;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class AppCopyQueryBo {

    @Schema(name = "type", description = "类型，1-后端，2-前端")
    private Integer type;

    @Schema(name = "text_key", description = "文案key")
    private String textKey;

    @Schema(name = "text_content", description = "文案多语言配置")
    private String textContent;

    @Schema(name = "description", description = "文案说明")
    private String description;

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Map<String, Object> params = new HashMap<>();
}
