package com.igg.api.controller.push;

import com.igg.api.domain.bo.push.PushDataBo;
import com.igg.api.domain.vo.push.PushDataVo;
import com.igg.api.manager.push.PushDataManager;
import com.igg.common.core.domain.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 客户端拉取推送素材
 */
@Tag(name = "推送数据")
@Slf4j
@RestController
@RequestMapping("/api/push")
@RequiredArgsConstructor
public class PushDataController {

    private final PushDataManager pushDataManager;

    @Operation(summary = "获取擦边视频推送数据")
    @PostMapping("/edgingVideo")
    public R<PushDataVo> getEdgingVideoPush(@RequestBody(required = false) PushDataBo bo) {
        return R.data(pushDataManager.getEdgingVideoPush(bo));
    }

    @Operation(summary = "获取热门视频推送数据")
    @PostMapping("/hotVideo")
    public R<PushDataVo> getHotVideoPush(@RequestBody(required = false) PushDataBo bo) {
        return R.data(pushDataManager.getHotVideoPush(bo));
    }
}
