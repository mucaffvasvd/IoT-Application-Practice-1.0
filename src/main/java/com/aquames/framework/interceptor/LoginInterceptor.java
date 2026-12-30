package com.aquames.framework.interceptor;

import com.aquames.common.Constants;
import com.aquames.common.Result;
import com.aquames.framework.security.LoginUser;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * 登录拦截器：未登录的页面请求重定向到 /login，Ajax/JSON 请求返回 401 Result；
 * 已登录时把当前用户、菜单树与当前路径放入 request 供页面渲染。
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        Object attribute = session == null ? null : session.getAttribute(Constants.SESSION_USER);
        if (attribute instanceof LoginUser) {
            LoginUser user = (LoginUser) attribute;
            request.setAttribute("loginUser", user);
            request.setAttribute("menus", session.getAttribute(Constants.SESSION_MENUS));
            String uri = request.getRequestURI();
            String contextPath = request.getContextPath();
            if (uri != null && contextPath != null && !contextPath.isEmpty() && uri.startsWith(contextPath)) {
                uri = uri.substring(contextPath.length());
            }
            request.setAttribute("currentPath", uri);
            return true;
        }
        if (isAjaxRequest(request)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setCharacterEncoding("UTF-8");
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(OBJECT_MAPPER.writeValueAsString(Result.fail(401, "未登录或会话已超时，请重新登录")));
        } else {
            response.sendRedirect(request.getContextPath() + "/login");
        }
        return false;
    }

    private boolean isAjaxRequest(HttpServletRequest request) {
        String uri = request.getRequestURI();
        if (uri != null && uri.startsWith(request.getContextPath() + "/api/")) {
            return true;
        }
        String requestedWith = request.getHeader("X-Requested-With");
        if ("XMLHttpRequest".equalsIgnoreCase(requestedWith)) {
            return true;
        }
        String accept = request.getHeader("Accept");
        return accept != null && accept.contains("application/json");
    }
}
