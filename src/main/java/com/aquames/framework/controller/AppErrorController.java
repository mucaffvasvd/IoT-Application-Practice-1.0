package com.aquames.framework.controller;

import com.aquames.common.Result;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 统一错误控制器（V3-04）：
 * 未匹配的 /api 路由与接口错误统一输出 Result JSON（HTTP 状态保持 404/405/500 等），
 * 页面错误继续渲染 error/403、error/404、error 模板，替代 Spring 默认错误 JSON。
 */
@Controller
public class AppErrorController implements ErrorController {

    @RequestMapping("/error")
    public Object handleError(HttpServletRequest request, HttpServletResponse response, Model model) {
        int status = resolveStatus(request);
        String originalUri = originalUri(request);
        boolean apiRequest = isApiRequest(originalUri, request);
        response.setStatus(status);
        if (apiRequest) {
            String message = messageFor(status);
            response.setContentType("application/json;charset=UTF-8");
            return ResponseEntity.status(status)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Result.fail(status, message));
        }
        model.addAttribute("status", status);
        if (status == HttpStatus.FORBIDDEN.value()) {
            return "error/403";
        }
        if (status == HttpStatus.NOT_FOUND.value()) {
            return "error/404";
        }
        return "error";
    }

    private int resolveStatus(HttpServletRequest request) {
        Object attr = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        if (attr instanceof Integer) {
            return (Integer) attr;
        }
        if (attr != null) {
            try {
                return Integer.parseInt(String.valueOf(attr));
            } catch (NumberFormatException ignored) {
                // ignore
            }
        }
        Object responseStatus = request.getAttribute("javax.servlet.error.status_code");
        if (responseStatus instanceof Integer) {
            return (Integer) responseStatus;
        }
        return HttpStatus.INTERNAL_SERVER_ERROR.value();
    }

    private String originalUri(HttpServletRequest request) {
        Object uri = request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);
        if (uri != null) {
            return String.valueOf(uri);
        }
        return request.getRequestURI();
    }

    private boolean isApiRequest(String originalUri, HttpServletRequest request) {
        String contextPath = request.getContextPath() == null ? "" : request.getContextPath();
        if (originalUri != null && originalUri.startsWith(contextPath + "/api/")) {
            return true;
        }
        if (originalUri != null && originalUri.equals(contextPath + "/api")) {
            return true;
        }
        String accept = request.getHeader("Accept");
        return accept != null && accept.contains("application/json");
    }

    private String messageFor(int status) {
        if (status == HttpStatus.NOT_FOUND.value()) {
            return "接口不存在";
        }
        if (status == HttpStatus.METHOD_NOT_ALLOWED.value()) {
            return "不支持的请求方法";
        }
        if (status == HttpStatus.FORBIDDEN.value()) {
            return "无权限访问";
        }
        if (status == HttpStatus.BAD_REQUEST.value()) {
            return "请求参数错误";
        }
        if (status >= 500) {
            return "系统繁忙，请稍后重试";
        }
        return "请求处理失败";
    }
}
