package com.aquames.framework.security;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * 将当前会话的 CSRF Token 暴露给所有 Thymeleaf 视图（${_csrf}），
 * 供页面 head 的 meta 与登录表单隐藏域使用。
 */
@ControllerAdvice
public class CsrfModelAdvice {

    @ModelAttribute(CsrfFilter.TOKEN_ATTR)
    public String csrfToken(HttpServletRequest request) {
        Object attr = request.getAttribute(CsrfFilter.TOKEN_ATTR);
        if (attr instanceof String) {
            return (String) attr;
        }
        HttpSession session = request.getSession(false);
        Object token = session == null ? null : session.getAttribute(CsrfFilter.TOKEN_ATTR);
        return token instanceof String ? (String) token : "";
    }
}
