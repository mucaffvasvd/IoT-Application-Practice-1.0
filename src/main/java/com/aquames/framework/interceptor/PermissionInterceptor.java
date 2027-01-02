package com.aquames.framework.interceptor;

import com.aquames.common.BusinessException;
import com.aquames.common.Result;
import com.aquames.framework.annotation.RequiresAnyPerm;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.framework.security.SecurityUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

/**
 * 权限拦截器：解析 @RequiresPerm 与 @RequiresAnyPerm 并校验会话用户的权限标识集合。
 * JSON 接口无权限时返回 HTTP 403 + Result(403)；页面请求转发到无权限提示页。
 */
@Component
public class PermissionInterceptor implements HandlerInterceptor {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        HandlerMethod handlerMethod = (HandlerMethod) handler;
        RequiresPerm annotation = handlerMethod.getMethodAnnotation(RequiresPerm.class);
        if (annotation == null) {
            annotation = handlerMethod.getBeanType().getAnnotation(RequiresPerm.class);
        }
        RequiresAnyPerm anyAnnotation = handlerMethod.getMethodAnnotation(RequiresAnyPerm.class);
        if (anyAnnotation == null) {
            anyAnnotation = handlerMethod.getBeanType().getAnnotation(RequiresAnyPerm.class);
        }
        if (annotation == null && anyAnnotation == null) {
            return true;
        }
        boolean allowed;
        String requiredText;
        if (annotation != null) {
            allowed = SecurityUtils.hasPerm(request, annotation.value());
            requiredText = annotation.value();
        } else {
            allowed = false;
            for (String perm : anyAnnotation.value()) {
                if (SecurityUtils.hasPerm(request, perm)) {
                    allowed = true;
                    break;
                }
            }
            requiredText = String.join(" / ", Arrays.asList(anyAnnotation.value()));
        }
        if (!allowed) {
            if (isJsonRequest(request)) {
                // 直接写出 JSON，避免拦截器异常受请求 Accept 头影响而落到 500 错误页
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setCharacterEncoding("UTF-8");
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write(OBJECT_MAPPER.writeValueAsString(
                        Result.fail(Result.CODE_FORBIDDEN, "无权限访问：" + requiredText)));
                return false;
            }
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.getRequestDispatcher("/error/403").forward(request, response);
            return false;
        }
        return true;
    }

    private boolean isJsonRequest(HttpServletRequest request) {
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
