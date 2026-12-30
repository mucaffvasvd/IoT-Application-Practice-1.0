package com.aquames.framework.interceptor;

import com.aquames.common.BusinessException;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.framework.security.SecurityUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 权限拦截器：解析 @RequiresPerm 并校验会话用户的权限标识集合。
 */
@Component
public class PermissionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        HandlerMethod handlerMethod = (HandlerMethod) handler;
        RequiresPerm annotation = handlerMethod.getMethodAnnotation(RequiresPerm.class);
        if (annotation == null) {
            annotation = handlerMethod.getBeanType().getAnnotation(RequiresPerm.class);
        }
        if (annotation == null) {
            return true;
        }
        if (!SecurityUtils.hasPerm(request, annotation.value())) {
            throw new BusinessException(403, "无权限访问：" + annotation.value());
        }
        return true;
    }
}