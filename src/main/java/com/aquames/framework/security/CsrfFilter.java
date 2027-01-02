package com.aquames.framework.security;

import com.aquames.common.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * CSRF 防护过滤器：
 * 1. 为每个页面会话生成随机 CSRF Token 并放入 Session/Request，页面通过 meta 与表单隐藏域输出；
 * 2. 所有写请求（POST/PUT/PATCH/DELETE）必须通过 X-CSRF-TOKEN 请求头或 _csrf 参数提交一致 Token；
 * 3. 若浏览器携带 Origin/Referer，则同时校验其与当前站点同源；
 * 4. 静态资源不参与 Token 生成，校验失败返回 HTTP 403 JSON。
 */
@Component
public class CsrfFilter extends OncePerRequestFilter {

    public static final String TOKEN_ATTR = "_csrf";
    public static final String HEADER_NAME = "X-CSRF-TOKEN";
    public static final String PARAM_NAME = "_csrf";

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        if (uri == null) {
            return false;
        }
        return uri.startsWith("/css/") || uri.startsWith("/js/") || uri.startsWith("/lib/")
                || uri.startsWith("/images/") || "/favicon.ico".equals(uri) || "/favicon.svg".equals(uri);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String method = request.getMethod() == null ? "GET" : request.getMethod().toUpperCase();
        if ("GET".equals(method) || "HEAD".equals(method) || "OPTIONS".equals(method) || "TRACE".equals(method)) {
            HttpSession session = request.getSession(true);
            String token = (String) session.getAttribute(TOKEN_ATTR);
            if (token == null || token.isEmpty()) {
                token = generateToken();
                session.setAttribute(TOKEN_ATTR, token);
            }
            request.setAttribute(TOKEN_ATTR, token);
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = request.getSession(false);
        String expected = session == null ? null : (String) session.getAttribute(TOKEN_ATTR);
        String actual = request.getHeader(HEADER_NAME);
        if (actual == null || actual.isEmpty()) {
            actual = request.getParameter(PARAM_NAME);
        }
        if (expected == null || actual == null || !constantTimeEquals(expected, actual)) {
            reject(response, "CSRF 校验失败：请求缺少或携带了无效的安全令牌，请刷新页面后重试");
            return;
        }
        String sourceError = checkOriginAndReferer(request);
        if (sourceError != null) {
            reject(response, sourceError);
            return;
        }
        chain.doFilter(request, response);
    }

    private String generateToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private boolean constantTimeEquals(String expected, String actual) {
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), actual.getBytes(StandardCharsets.UTF_8));
    }

    private String checkOriginAndReferer(HttpServletRequest request) {
        String origin = request.getHeader("Origin");
        if (origin != null && !origin.trim().isEmpty()) {
            return isSameOrigin(request, origin.trim()) ? null : "跨站请求来源校验失败：Origin 与当前站点不一致";
        }
        String referer = request.getHeader("Referer");
        if (referer != null && !referer.trim().isEmpty()) {
            return isSameOrigin(request, referer.trim()) ? null : "跨站请求来源校验失败：Referer 与当前站点不一致";
        }
        // 非浏览器客户端（如 curl / 自动化脚本）不带 Origin/Referer，仍必须提供正确 Token
        return null;
    }

    private boolean isSameOrigin(HttpServletRequest request, String value) {
        try {
            URI uri = new URI(value);
            String scheme = uri.getScheme();
            String host = uri.getHost();
            if (scheme == null || host == null) {
                return false;
            }
            if (!scheme.equalsIgnoreCase(request.getScheme())) {
                return false;
            }
            int port = uri.getPort();
            if (port < 0) {
                port = "https".equalsIgnoreCase(scheme) ? 443 : 80;
            }
            if (port != request.getServerPort()) {
                return false;
            }
            String requestHost = request.getServerName();
            if (host.equalsIgnoreCase(requestHost)) {
                return true;
            }
            return isLoopbackAlias(host) && isLoopbackAlias(requestHost);
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isLoopbackAlias(String host) {
        return "localhost".equalsIgnoreCase(host) || "127.0.0.1".equals(host) || "::1".equals(host)
                || "0:0:0:0:0:0:0:1".equals(host);
    }

    private void reject(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(OBJECT_MAPPER.writeValueAsString(Result.fail(Result.CODE_FORBIDDEN, message)));
    }
}
