package com.aquames.framework.security;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 登录会话中保存的用户信息（登录成功时写入 Session）。
 */
@Data
public class LoginUser implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long userId;
    private String userName;
    private String nickName;
    private String orgName;
    /** 启用状态的角色名称，用于顶栏展示 */
    private List<String> roleNames = new ArrayList<>();
    /** 启用状态的角色标识，如 admin、planner */
    private List<String> roleKeys = new ArrayList<>();
    /** 权限标识集合；超级管理员为 *:*:* */
    private Set<String> perms = new HashSet<>();

    public boolean hasPerm(String perm) {
        if (perms == null) {
            return false;
        }
        return perms.contains("*:*:*") || perms.contains(perm);
    }

    public boolean isAdmin() {
        return roleKeys != null && roleKeys.contains("admin");
    }

    /** 顶栏展示用：角色名称以顿号连接 */
    public String getRoleNamesText() {
        return roleNames == null ? "" : String.join("、", roleNames);
    }
}
