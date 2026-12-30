package com.aquames.module.system.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpSession;

/**
 * 登录/登出控制器（W06 骨架占位）。
 * W07 接入 sys_user / sys_role / sys_menu 后替换为真实认证逻辑。
 */
@Controller
public class AuthController {

    @GetMapping({"/", "/index"})
    public String index() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam("username") String username,
                          @RequestParam("password") String password,
                          Model model) {
        // TODO W07：查询 sys_user -> BCrypt 校验 -> 加载角色与权限 -> 写入 Session
        model.addAttribute("error", "工程骨架阶段：登录认证将在 W07 公共平台（RBAC）模块接入");
        model.addAttribute("username", username);
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}