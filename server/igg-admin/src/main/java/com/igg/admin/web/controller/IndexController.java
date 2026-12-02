package com.igg.admin.web.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 首页
 */
@SaIgnore
@RestController
public class IndexController {

    @GetMapping("/")
    public String index() {
        return "AppAds Admin service is running.";
    }
}
