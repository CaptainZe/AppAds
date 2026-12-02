package com.igg.api.domain.vo.sys;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@Schema(description = "客户端参数")
public class AppParamsVo {

    @Schema(description = "参数列表", name = "params")
    private List<AppParamItemVo> params;
}
