package com.aquames.module.system.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.Constants;
import com.aquames.framework.security.LoginAttemptService;
import com.aquames.framework.security.LoginUser;
import com.aquames.module.system.entity.SysOperLog;
import com.aquames.module.system.entity.SysRole;
import com.aquames.module.system.entity.SysUser;
import com.aquames.module.system.mapper.SysMenuMapper;
import com.aquames.module.system.mapper.SysRoleMapper;
import com.aquames.module.system.mapper.SysUserMapper;
import com.aquames.module.system.service.AuthService;
import com.aquames.module.system.service.MenuService;
import com.aquames.module.system.service.OperLogService;
import com.aquames.module.system.vo.MenuTreeVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 认证服务实现：BCrypt 校验、角色/权限加载、最近登录信息回写。
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysMenuMapper menuMapper;
    private final MenuService menuService;
    private final OperLogService operLogService;
    private final BCryptPasswordEncoder passwordEncoder;
    private final LoginAttemptService loginAttemptService;

    public AuthServiceImpl(SysUserMapper userMapper, SysRoleMapper roleMapper, SysMenuMapper menuMapper,
                           MenuService menuService, OperLogService operLogService,
                           BCryptPasswordEncoder passwordEncoder,
                           LoginAttemptService loginAttemptService) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.menuMapper = menuMapper;
        this.menuService = menuService;
        this.operLogService = operLogService;
        this.passwordEncoder = passwordEncoder;
        this.loginAttemptService = loginAttemptService;
    }

    @Override
    public LoginUser login(String username, String password, String loginIp) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new BusinessException("请输入登录账号和密码");
        }
        String loginName = username.trim();
        // 账号或 IP 处于临时锁定期时直接拒绝，不再校验密码
        loginAttemptService.checkBlocked(loginName, loginIp);
        SysUser user = userMapper.selectByUserName(loginName);
        // 账号不存在与密码错误返回同一提示，避免账号枚举；失败计数达到阈值时抛出 429 锁定提示
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            loginAttemptService.recordFailure(loginName, loginIp);
            throw new BusinessException("账号或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == Constants.STATUS_DISABLED) {
            throw new BusinessException("账号已停用，请联系管理员");
        }
        List<SysRole> roles = roleMapper.selectRolesByUserId(user.getUserId());
        if (roles.isEmpty()) {
            throw new BusinessException("账号未分配角色或角色已停用，请联系管理员");
        }

        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(user.getUserId());
        loginUser.setUserName(user.getUserName());
        loginUser.setNickName(user.getNickName());
        if (user.getOrgId() != null) {
            loginUser.setOrgName(userMapper.selectOrgNameById(user.getOrgId()));
        }

        List<String> roleNames = new ArrayList<>();
        List<String> roleKeys = new ArrayList<>();
        for (SysRole role : roles) {
            roleNames.add(role.getRoleName());
            roleKeys.add(role.getRoleKey());
        }
        loginUser.setRoleNames(roleNames);
        loginUser.setRoleKeys(roleKeys);

        Set<String> perms = new HashSet<>();
        if (roleKeys.contains(Constants.ROLE_KEY_ADMIN)) {
            perms.add(Constants.PERM_ALL);
        } else {
            perms.addAll(menuMapper.selectPermsByUserId(user.getUserId()));
        }
        loginUser.setPerms(perms);

        try {
            userMapper.updateLoginInfo(user.getUserId(), loginIp, LocalDateTime.now());
        } catch (Exception e) {
            // 最近登录信息回写失败不影响登录
            log.warn("更新用户最近登录信息失败: userId={}, {}", user.getUserId(), e.getMessage());
        }
        loginAttemptService.reset(loginName, loginIp);
        return loginUser;
    }

    @Override
    public List<MenuTreeVO> loadMenus(Long userId) {
        return menuService.listUserMenus(userId);
    }

    @Override
    public boolean checkPermission(Long userId, String perm) {
        if (userId == null || perm == null || perm.trim().isEmpty()) {
            return false;
        }
        if (userId == Constants.ADMIN_USER_ID) {
            return true;
        }
        List<SysRole> roles = roleMapper.selectRolesByUserId(userId);
        for (SysRole role : roles) {
            if (Constants.ROLE_KEY_ADMIN.equals(role.getRoleKey())) {
                return true;
            }
        }
        List<String> perms = menuMapper.selectPermsByUserId(userId);
        for (String p : perms) {
            if (Constants.PERM_ALL.equals(p) || perm.equals(p)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void recordLoginLog(String username, String deptName, boolean success, String errorMsg, String ip, long costMs) {
        try {
            String operName = username == null ? "" : username.trim();
            if (operName.length() > 50) {
                operName = operName.substring(0, 50);
            }
            LocalDateTime now = LocalDateTime.now();
            SysOperLog operLog = new SysOperLog();
            operLog.setTitle("用户登录");
            operLog.setBusinessType(Constants.LOG_BIZ_OTHER);
            operLog.setMethod("com.aquames.module.system.controller.AuthController.doLogin");
            operLog.setRequestMethod("POST");
            operLog.setOperName(operName);
            operLog.setDeptName(deptName);
            operLog.setOperUrl("/login");
            operLog.setOperIp(ip);
            operLog.setOperParam("{\"username\":\"" + operName.replace("\"", "").replace("\\", "") + "\"}");
            operLog.setJsonResult(success ? "{\"code\":200,\"message\":\"登录成功\"}" : null);
            operLog.setStatus(success ? Constants.LOG_STATUS_SUCCESS : Constants.LOG_STATUS_FAIL);
            operLog.setErrorMsg(errorMsg);
            operLog.setOperTime(now);
            operLog.setCostTime(Math.max(costMs, 0L));
            operLog.setCreateBy(operName);
            operLog.setCreateTime(now);
            operLog.setUpdateBy(operName);
            operLog.setUpdateTime(now);
            operLogService.record(operLog);
        } catch (Exception e) {
            // 日志记录失败不能影响登录流程
            log.warn("记录登录日志失败: {}", e.getMessage());
        }
    }
}
