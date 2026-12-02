package com.igg.admin.domain.bo.base;

import com.igg.mybatis.domain.AppCopy;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@AutoMapper(target = AppCopy.class, reverseConvertGenerate = false)
public class AppCopyEditBo {

    @NotNull(message = "id不能为空")
    @Schema(name = "id", description = "主键ID")
    private Long id;

    @NotNull(message = "类型不能为空")
    @Schema(name = "type", description = "类型，1-后端，2-前端")
    private Integer type;

    @NotBlank(message = "文案key不能为空")
    @Schema(name = "text_key", description = "文案key，唯一")
    private String textKey;

    @NotBlank(message = "文案多语言配置不能为空")
    @Schema(name = "text_content", description = "文案多语言配置")
    private String textContent;

    @Schema(name = "description", description = "文案说明")
    private String description;
}
