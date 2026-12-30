package com.aquames.framework.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 通用错误页控制器：权限拦截器在页面无权限时转发到 /error/403。
 */
@Controller
public class ErrorPageController {

    @GetMapping("/error/403")
    public String forbidden() {
        return "error/403";
    }
}
