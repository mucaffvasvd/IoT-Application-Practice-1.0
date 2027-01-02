package com.aquames.module.system.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.Constants;
import com.aquames.common.PasswordPolicy;
import com.aquames.common.Result;
import com.aquames.module.system.dto.RegisterDTO;
import com.aquames.module.system.entity.SysOperLog;
import com.aquames.module.system.entity.SysUser;
import com.aquames.module.system.mapper.SysUserMapper;
import com.aquames.module.system.service.OperLogService;
import com.aquames.module.system.service.RegisterService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 账号自助注册实现：BCrypt 加密存储密码，注册后默认无角色/无权限；
 * 注册成功与失败尝试均写入 sys_oper_log（含来源 IP，不记录密码）。
 */
@Service
public class RegisterServiceImpl implements RegisterService {

    private static final Logger log = LoggerFactory.getLogger(RegisterServiceImpl.class);

    private final SysUserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder;
    private final OperLogService operLogService;

    public RegisterServiceImpl(SysUserMapper userMapper, BCryptPasswordEncoder passwordEncoder,
                               OperLogService operLogService) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.operLogService = operLogService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterDTO dto, String clientIp) {
        long start = System.currentTimeMillis();
        String userName = dto.getUserName() == null ? "" : dto.getUserName().trim();
        String nickName = dto.getNickName() == null ? "" : dto.getNickName().trim();
        String password = dto.getPassword() == null ? "" : dto.getPassword();
        String confirmPassword = dto.getConfirmPassword() == null ? "" : dto.getConfirmPassword();
        if (!password.equals(confirmPassword)) {
            throw new BusinessException("两次输入的密码不一致");
        }
        PasswordPolicy.validate(password, userName, "密码");
        if (userMapper.countByUserName(userName, null) > 0) {
            throw new BusinessException(Result.CODE_CONFLICT, "登录账号已存在，请更换账号");
        }

        LocalDateTime now = LocalDateTime.now();
        SysUser user = new SysUser();
        user.setUserName(userName);
        user.setNickName(nickName);
        user.setPassword(passwordEncoder.encode(password));
        user.setPhone(trimToNull(dto.getPhone()));
        user.setEmail(trimToNull(dto.getEmail()));
        // 账号状态正常，但故意不写入 sys_user_role：未分配角色时认证服务会拒绝登录
        user.setStatus(Constants.STATUS_NORMAL);
        user.setPwdUpdateTime(now);
        user.setRemark("自助注册，待管理员分配角色权限");
        user.setCreateBy("register");
        user.setCreateTime(now);
        user.setUpdateBy("register");
        user.setUpdateTime(now);
        try {
            userMapper.insertUser(user);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(Result.CODE_CONFLICT, "登录账号已存在，请更换账号");
        }
        recordLog(userName, clientIp, true, null, System.currentTimeMillis() - start);
    }

    @Override
    public void recordFailure(String username, String clientIp, String errorMsg) {
        recordLog(username, clientIp, false, errorMsg, 0L);
    }

    private void recordLog(String username, String clientIp, boolean success, String errorMsg, long costMs) {
        try {
            String operName = username == null ? "" : username.trim();
            if (operName.length() > 50) {
                operName = operName.substring(0, 50);
            }
            LocalDateTime now = LocalDateTime.now();
            SysOperLog operLog = new SysOperLog();
            operLog.setTitle("用户注册");
            operLog.setBusinessType(Constants.LOG_BIZ_OTHER);
            operLog.setMethod("com.aquames.module.system.controller.RegisterController.register");
            operLog.setRequestMethod("POST");
            operLog.setOperName(operName);
            operLog.setOperUrl("/register");
            operLog.setOperIp(clientIp);
            operLog.setOperParam("{\"username\":\"" + operName.replace("\"", "").replace("\\", "") + "\"}");
            operLog.setJsonResult(success ? "{\"code\":200,\"message\":\"注册成功，待管理员分配角色\"}" : null);
            operLog.setStatus(success ? Constants.LOG_STATUS_SUCCESS : Constants.LOG_STATUS_FAIL);
            operLog.setErrorMsg(errorMsg);
            operLog.setOperTime(now);
            operLog.setCostTime(Math.max(costMs, 0L));
            operLog.setCreateBy("register");
            operLog.setCreateTime(now);
            operLog.setUpdateBy("register");
            operLog.setUpdateTime(now);
            operLogService.record(operLog);
        } catch (Exception e) {
            // 审计日志失败不影响注册流程
            log.warn("记录注册日志失败: {}", e.getMessage());
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String s = value.trim();
        return s.isEmpty() ? null : s;
    }
}
