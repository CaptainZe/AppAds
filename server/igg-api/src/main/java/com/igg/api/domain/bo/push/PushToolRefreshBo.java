package com.igg.api.domain.bo.push;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PushToolRefreshBo {

    @NotBlank(message = "packageId 不能为空")
    private String packageId;
}
