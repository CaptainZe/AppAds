package com.igg.api.controller.enter;

import com.igg.api.domain.bo.user.UserInitBo;
import com.igg.api.domain.vo.user.UserInitVo;
import com.igg.api.manager.user.UserLogicManager;
import com.igg.common.core.annotation.TokenPass;
import com.igg.common.core.domain.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 进端初始化
 */
@Tag(name = "进端初始化")
@Slf4j
@RestController
@RequestMapping("/api/enter")
@RequiredArgsConstructor
public class EnterController {

    private final UserLogicManager userLogicManager;

    @Operation(summary = "初始化")
    @TokenPass
    @PostMapping("/init")
    public R<UserInitVo> init(@Validated @RequestBody UserInitBo bo) {
        return R.data(userLogicManager.appInit(bo));
    }
}
