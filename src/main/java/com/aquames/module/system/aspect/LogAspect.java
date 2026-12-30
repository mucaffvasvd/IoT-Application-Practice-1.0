package com.aquames.module.system.aspect;

import com.aquames.common.BusinessException;
import com.aquames.common.Constants;
import com.aquames.framework.annotation.OperLog;
import com.aquames.framework.security.LoginUser;
import com.aquames.framework.security.SecurityUtils;
import com.aquames.module.system.entity.SysOperLog;
import com.aquames.module.system.service.OperLogService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 操作日志切面：拦截标注 @OperLog 的 Controller 方法，将操作人、参数（脱敏）、
 * 返回结果、耗时与异常信息写入 sys_oper_log。日志写入失败不影响主业务。
 */
@Aspect
@Component
public class LogAspect {

    private static final Logger log = LoggerFactory.getLogger(LogAspect.class);

    private static final int MAX_TEXT_LENGTH = 2000;
    private static final Pattern SENSITIVE_JSON_PATTERN = Pattern.compile(
            "(?i)(\"(?:[a-z0-9_]*password|pwd|oldpwd|newpwd)\"\\s*:\\s*\")[^\"]*(\")");

    private final OperLogService operLogService;
    private final ObjectMapper objectMapper;

    public LogAspect(OperLogService operLogService, ObjectMapper objectMapper) {
        this.operLogService = operLogService;
        this.objectMapper = objectMapper;
    }

    @Around("@annotation(operLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperLog operLog) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = null;
        Throwable error = null;
        try {
            result = joinPoint.proceed();
            return result;
        } catch (Throwable t) {
            error = t;
            throw t;
        } finally {
            try {
                saveLog(joinPoint, operLog, result, error, System.currentTimeMillis() - start);
            } catch (Exception e) {
                log.warn("写入操作日志失败: {}", e.getMessage());
            }
        }
    }

    private void saveLog(ProceedingJoinPoint joinPoint, OperLog operLog, Object result,
                         Throwable error, long costMs) {
        HttpServletRequest request = currentRequest();
        LoginUser loginUser = SecurityUtils.getLoginUser();

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String methodName = signature.getDeclaringTypeName() + "." + signature.getName();
        if (methodName.length() > 100) {
            methodName = methodName.substring(0, 100);
        }
        String operName = loginUser == null ? null : loginUser.getUserName();
        String deptName = loginUser == null ? null : loginUser.getOrgName();

        LocalDateTime now = LocalDateTime.now();
        SysOperLog operLogEntity = new SysOperLog();
        operLogEntity.setTitle(operLog.title());
        operLogEntity.setBusinessType(operLog.businessType());
        operLogEntity.setMethod(methodName);
        operLogEntity.setRequestMethod(request == null ? null : request.getMethod());
        operLogEntity.setOperName(operName);
        operLogEntity.setDeptName(truncate(deptName, 50));
        operLogEntity.setOperUrl(request == null ? null : truncate(request.getRequestURI(), 255));
        operLogEntity.setOperIp(request == null ? null : getClientIp(request));
        operLogEntity.setOperParam(truncate(serializeParams(joinPoint, method), MAX_TEXT_LENGTH));
        operLogEntity.setJsonResult(error == null ? truncate(serializeResult(result), MAX_TEXT_LENGTH) : null);
        operLogEntity.setStatus(error == null ? Constants.LOG_STATUS_SUCCESS : Constants.LOG_STATUS_FAIL);
        if (error != null) {
            String msg = error instanceof BusinessException
                    ? error.getMessage()
                    : error.getClass().getSimpleName() + ": " + error.getMessage();
            operLogEntity.setErrorMsg(truncate(msg, MAX_TEXT_LENGTH));
        }
        operLogEntity.setOperTime(now);
        operLogEntity.setCostTime(Math.max(costMs, 0L));
        operLogEntity.setCreateBy(operName);
        operLogEntity.setCreateTime(now);
        operLogEntity.setUpdateBy(operName);
        operLogEntity.setUpdateTime(now);
        operLogService.record(operLogEntity);
    }

    private String serializeParams(ProceedingJoinPoint joinPoint, Method method) {
        Object[] args = joinPoint.getArgs();
        if (args == null || args.length == 0) {
            return null;
        }
        String[] names = new DefaultParameterNameDiscoverer().getParameterNames(method);
        Map<String, Object> params = new LinkedHashMap<>();
        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            if (arg instanceof ServletRequest || arg instanceof ServletResponse
                    || arg instanceof BindingResult || arg instanceof Model) {
                continue;
            }
            String name = names != null && i < names.length ? names[i] : "arg" + i;
            String lower = name.toLowerCase();
            if (lower.contains("password") || lower.contains("pwd")) {
                params.put(name, "******");
            } else if (arg instanceof MultipartFile) {
                MultipartFile file = (MultipartFile) arg;
                params.put(name, "[file]" + file.getOriginalFilename());
            } else {
                params.put(name, arg);
            }
        }
        if (params.isEmpty()) {
            return null;
        }
        try {
            return maskSensitive(truncate(objectMapper.writeValueAsString(params), MAX_TEXT_LENGTH));
        } catch (Exception e) {
            return "[参数序列化失败]";
        }
    }

    private String serializeResult(Object result) {
        if (result == null || result instanceof ServletResponse || result instanceof String) {
            return null;
        }
        try {
            return truncate(objectMapper.writeValueAsString(result), MAX_TEXT_LENGTH);
        } catch (Exception e) {
            return "[结果序列化失败]";
        }
    }

    private String maskSensitive(String json) {
        if (json == null || json.isEmpty()) {
            return json;
        }
        return SENSITIVE_JSON_PATTERN.matcher(json).replaceAll("$1******$2");
    }

    private HttpServletRequest currentRequest() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof ServletRequestAttributes) {
            return ((ServletRequestAttributes) attributes).getRequest();
        }
        return null;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.trim().isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            int comma = ip.indexOf(',');
            if (comma > 0) {
                ip = ip.substring(0, comma);
            }
        } else {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.trim().isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            ip = "127.0.0.1";
        }
        return truncate(ip, 64);
    }

    private String truncate(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
