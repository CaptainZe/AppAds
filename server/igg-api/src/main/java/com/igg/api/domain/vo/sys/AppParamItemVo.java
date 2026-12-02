package com.igg.api.domain.vo.sys;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "客户端参数项")
public class AppParamItemVo {

    @Schema(description = "参数key", name = "key")
    private String key;

    @Schema(description = "参数值", name = "value")
    private String value;
}
