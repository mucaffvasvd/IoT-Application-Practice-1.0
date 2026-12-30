package com.aquames.framework.security;

import lombok.Data;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

/**
 * 登录会话中保存的用户信息（W07 登录成功时写入 Session）。
 */
@Data
public class LoginUser implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long userId;
    private String userName;
    private String nickName;
    private Set<String> perms = new HashSet<>();

    public boolean hasPerm(String perm) {
        if (perms == null) {
            return false;
        }
        return perms.contains("*:*:*") || perms.contains(perm);
    }
}