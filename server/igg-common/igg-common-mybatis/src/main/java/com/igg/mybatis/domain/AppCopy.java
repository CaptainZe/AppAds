package com.igg.mybatis.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.igg.mybatis.core.domain.BizEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * APP文案管理 biz_app_copy
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_app_copy")
public class AppCopy extends BizEntity {

    @Schema(name = "type", description = "类型，1-后端，2-前端")
    private Integer type;

    @Schema(name = "text_key", description = "文案key，唯一")
    private String textKey;

    @Schema(name = "text_content", description = "文案多语言配置")
    private String textContent;

    @Schema(name = "description", description = "文案说明")
    private String description;
}
