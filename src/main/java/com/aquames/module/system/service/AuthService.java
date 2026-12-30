package com.aquames.module.system.service;

import com.aquames.framework.security.LoginUser;
import com.aquames.module.system.vo.MenuTreeVO;

import java.util.List;

/**
 * 认证与会话服务：登录校验、菜单与权限加载。
 */
public interface AuthService {

    /** 账号密码登录（BCrypt 校验），成功更新最近登录 IP/时间并返回会话用户 */
    LoginUser login(String username, String password, String loginIp);

    /** 加载用户可见目录/菜单树（侧边栏） */
    List<MenuTreeVO> loadMenus(Long userId);

    /** 校验用户是否具备某权限标识 */
    boolean checkPermission(Long userId, String perm);

    /** 记录登录成功/失败日志到 sys_oper_log */
    void recordLoginLog(String username, String deptName, boolean success, String errorMsg, String ip, long costMs);
}
