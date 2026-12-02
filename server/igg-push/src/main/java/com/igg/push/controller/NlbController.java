package com.igg.push.controller;


import cn.dev33.satoken.annotation.SaIgnore;
import com.igg.common.core.utils.DateUtils;
import com.igg.common.core.utils.SysRunUtils;
import com.igg.push.utils.AsyncActiveUtil;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * close/start token 按项目写死，开新项目时务必换新值。
 */
@Hidden
@Slf4j
@RestController
@RequestMapping("/api/nlb")
public class NlbController {

    /** AppAds 专用，勿复用他项目 token */
    private static final String NLB_TOKEN = "S6EOxlQhYv7XtUj3";

    private Long procStartTime = 0L;

    @PostConstruct
    public void init() {
        procStartTime = System.currentTimeMillis();
    }

    @SaIgnore
    @GetMapping("/ping")
    public int ping(HttpServletResponse response, HttpServletRequest request) {
        if (SysRunUtils.isRun()) {
            if (!SysRunUtils.isInited()) {
                log.info("GCP NLB check return error. no init!");
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                return 0;
            }

            // 对齐 AVM：2 分钟内有消费循环心跳即视为健康
            if (!AsyncActiveUtil.isActive(120)) {
                log.error("GCP NLB check return error. no active!");
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                return 0;
            }

            log.info("GCP NLB check success. procStartTime: {}", DateUtils.timeMillisToBjsDate(procStartTime));
            return 1;
        } else {
            log.info("GCP NLB check return error. no run!");
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return 0;
        }
    }

    @SaIgnore
    @GetMapping("/close")
    public int close(@RequestParam(value = "token", required = false) String token) {
        if (!NLB_TOKEN.equals(token)) {
            return 0;
        }
        log.info("close GCP NLB check.");
        SysRunUtils.sysStop();
        return 1;
    }

    @SaIgnore
    @GetMapping("/start")
    public int start(@RequestParam(value = "token", required = false) String token) {
        if (!NLB_TOKEN.equals(token)) {
            return 0;
        }
        log.info("start GCP NLB check.");
        SysRunUtils.sysRun();
        return 1;
    }
}
