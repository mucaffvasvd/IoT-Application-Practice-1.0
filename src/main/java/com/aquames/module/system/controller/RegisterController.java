package com.aquames.module.system.controller;

import com.aquames.common.BusinessException;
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
import javax.validation.Valid;

/**
 * 账号注册控制器：公开访问 /register，注册仅创建无角色账号，由管理员后续分配角色权限。
 */
@Controller
public class RegisterController {

    private final RegisterService registerService;

    public RegisterController(RegisterService registerService) {
        this.registerService = registerService;
    }

    @GetMapping("/register")
    public String registerPage(HttpServletRequest request, Model model) {
        if (SecurityUtils.getLoginUser(request) != null) {
            return "redirect:/index";
        }
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new RegisterDTO());
        }
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterDTO form,
                           BindingResult bindingResult,
                           HttpServletRequest request, Model model) {
        if (SecurityUtils.getLoginUser(request) != null) {
            return "redirect:/index";
        }
        if (bindingResult.hasErrors()) {
            FieldError fieldError = bindingResult.getFieldError();
            model.addAttribute("error", fieldError != null ? fieldError.getDefaultMessage() : "请检查注册信息");
            return "register";
        }
        try {
            registerService.register(form);
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
        return "redirect:/login?registered=1";
    }
}
