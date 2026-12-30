package com.aquames.framework.security;

import com.aquames.common.Constants;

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

    public static Long getUserId(HttpServletRequest request) {
        LoginUser user = getLoginUser(request);
        return user == null ? null : user.getUserId();
    }

    public static String getUsername(HttpServletRequest request) {
        LoginUser user = getLoginUser(request);
        return user == null ? null : user.getUserName();
    }

    public static boolean hasPerm(HttpServletRequest request, String perm) {
        LoginUser user = getLoginUser(request);
        return user != null && user.hasPerm(perm);
    }
}