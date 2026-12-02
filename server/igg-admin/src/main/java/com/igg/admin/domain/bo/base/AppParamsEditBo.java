package com.igg.admin.domain.bo.base;

import com.igg.mybatis.domain.dto.AppParamItem;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class AppParamsEditBo {

    @NotNull(message = "id不能为空")
    @Schema(name = "id", description = "主键ID")
    private Long id;

    @NotBlank(message = "归属分包不能为空")
    @Schema(name = "package_id", description = "归属分包")
    private String packageId;

    @NotEmpty(message = "请至少配置一项参数")
    @Schema(description = "参数项列表")
    private List<AppParamItem> paramList;
}
