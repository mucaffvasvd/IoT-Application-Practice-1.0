package com.aquames.framework.security;

import com.aquames.common.Constants;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * 登录用户与权限工具类。
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static LoginUser getLoginUser(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object user = session.getAttribute(Constants.SESSION_USER);
        return user instanceof LoginUser ? (LoginUser) user : null;
    }

    /**
     * 从当前请求上下文获取登录用户（Service / AOP 切面使用，无请求上下文时返回 null）。
     */
    public static LoginUser getLoginUser() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (!(attributes instanceof ServletRequestAttributes)) {
            return null;
        }
        HttpServletRequest request = ((ServletRequestAttributes) attributes).getRequest();
        return getLoginUser(request);
    }

    public static Long getUserId(HttpServletRequest request) {
        LoginUser user = getLoginUser(request);
        return user == null ? null : user.getUserId();
    }

    public static String getUsername(HttpServletRequest request) {
        LoginUser user = getLoginUser(request);
        return user == null ? null : user.getUserName();
    }

    /** 当前登录账号；无登录上下文（如测试、初始化）时返回 system。 */
    public static String getCurrentUsername() {
        LoginUser user = getLoginUser();
        return user == null || user.getUserName() == null ? "system" : user.getUserName();
    }

    public static boolean hasPerm(HttpServletRequest request, String perm) {
        LoginUser user = getLoginUser(request);
        return user != null && user.hasPerm(perm);
    }
}
