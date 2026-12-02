package com.igg.admin.domain.bo.user;

import com.igg.mybatis.domain.User;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@AutoMapper(target = User.class, reverseConvertGenerate = false)
public class UserEditBo {

    @NotNull(message = "用户ID不能为空")
    @Schema(name = "id", description = "用户ID")
    private Long id;

    @NotNull(message = "用户类型不能为空")
    @Schema(name = "user_type", description = "用户类型")
    private Integer userType;
}
