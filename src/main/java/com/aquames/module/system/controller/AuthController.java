package com.aquames.module.system.controller;

import com.aquames.common.BusinessException;
import com.aquames.common.Constants;
import com.aquames.framework.security.LoginUser;
import com.aquames.framework.security.SecurityUtils;
import com.aquames.module.system.service.AuthService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * 登录/登出/工作台控制器。
 */
@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/")
    public String root(HttpServletRequest request) {
        return SecurityUtils.getLoginUser(request) == null ? "redirect:/login" : "redirect:/index";
    }

    @GetMapping("/login")
    public String loginPage(HttpServletRequest request) {
        if (SecurityUtils.getLoginUser(request) != null) {
            return "redirect:/index";
        }
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam(value = "username", required = false) String username,
                          @RequestParam(value = "password", required = false) String password,
                          HttpServletRequest request, Model model) {
        long start = System.currentTimeMillis();
        String ip = getClientIp(request);
        try {
            LoginUser user = authService.login(username, password, ip);
            long cost = System.currentTimeMillis() - start;
            authService.recordLoginLog(username, user.getOrgName(), true, null, ip, cost);
            // 登录成功后更换会话 ID，保留 CSRF Token，防止会话固定攻击
            request.changeSessionId();
            HttpSession session = request.getSession();
            session.setAttribute(Constants.SESSION_USER, user);
            session.setAttribute(Constants.SESSION_MENUS, authService.loadMenus(user.getUserId()));
            return "redirect:/index";
        } catch (BusinessException e) {
            long cost = System.currentTimeMillis() - start;
            authService.recordLoginLog(username, null, false, e.getMessage(), ip, cost);
            model.addAttribute("error", e.getMessage());
            model.addAttribute("username", username);
            return "login";
        }
    }

    @GetMapping("/index")
    public String index(HttpServletRequest request, Model model) {
        LoginUser user = SecurityUtils.getLoginUser(request);
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("pageTitle", "工作台");
        return "index";
    }

    @GetMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/login?logout=1";
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.trim().isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            int comma = ip.indexOf(',');
            if (comma > 0) {
                ip = ip.substring(0, comma);
            }
        } else {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.trim().isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            ip = "127.0.0.1";
        }
        return ip.length() > 64 ? ip.substring(0, 64) : ip;
    }
}
