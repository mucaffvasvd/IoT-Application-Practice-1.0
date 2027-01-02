package com.aquames.module.system.controller;

import com.aquames.common.BusinessException;
import com.aquames.framework.security.ClientIpResolver;
import com.aquames.framework.security.RegisterGuard;
import com.aquames.framework.security.SecurityUtils;
import com.aquames.module.system.dto.RegisterDTO;
import com.aquames.module.system.service.RegisterService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

/**
 * 账号注册控制器：公开访问 /register，注册仅创建无角色账号，由管理员后续分配角色权限。
 * V3-06：支持注册开关与按来源 IP 限流，注册成功/失败尝试均写审计日志（含来源 IP）。
 */
@Controller
public class RegisterController {

    private final RegisterService registerService;
    private final RegisterGuard registerGuard;
    private final ClientIpResolver clientIpResolver;

    public RegisterController(RegisterService registerService, RegisterGuard registerGuard,
                              ClientIpResolver clientIpResolver) {
        this.registerService = registerService;
        this.registerGuard = registerGuard;
        this.clientIpResolver = clientIpResolver;
    }

    @GetMapping("/register")
    public String registerPage(HttpServletRequest request, Model model) {
        if (SecurityUtils.getLoginUser(request) != null) {
            return "redirect:/index";
        }
        if (!registerGuard.isEnabled()) {
            return "redirect:/login?registerDisabled=1";
        }
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new RegisterDTO());
        }
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterDTO form,
                           BindingResult bindingResult,
                           HttpServletRequest request, HttpServletResponse response, Model model) {
        if (SecurityUtils.getLoginUser(request) != null) {
            return "redirect:/index";
        }
        if (!registerGuard.isEnabled()) {
            return "redirect:/login?registerDisabled=1";
        }
        String clientIp = clientIpResolver.resolve(request);
        try {
            registerGuard.checkAndRecord(clientIp);
        } catch (BusinessException e) {
            response.setStatus(e.getCode());
            model.addAttribute("error", e.getMessage());
            return "register";
        }
        if (bindingResult.hasErrors()) {
            FieldError fieldError = bindingResult.getFieldError();
            String message = fieldError != null ? fieldError.getDefaultMessage() : "请检查注册信息";
            model.addAttribute("error", message);
            return "register";
        }
        try {
            registerService.register(form, clientIp);
        } catch (BusinessException e) {
            registerService.recordFailure(form.getUserName(), clientIp, e.getMessage());
            model.addAttribute("error", e.getMessage());
            return "register";
        }
        return "redirect:/login?registered=1";
    }
}
