package com.igg.api.domain.vo.sys;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "检查更新 业务对象")
public class CheckVersionVo {
    @Schema(description = "更新结果(0-没更新 1-有更新)", allowableValues = {"0", "1"})
    private int update;

    @Schema(description = "更新信息")
    private UpdateVersionVo info;
}
