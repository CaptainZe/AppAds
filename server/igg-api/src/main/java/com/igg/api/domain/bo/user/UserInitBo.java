package com.igg.api.domain.bo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(name = "UserInitBo", description = "用户初始化参数")
public class UserInitBo {

    @NotNull(message = "user type not blank")
    @Schema(name = "type", description = "用户类型 0游客 3谷歌")
    private Integer type;
}
