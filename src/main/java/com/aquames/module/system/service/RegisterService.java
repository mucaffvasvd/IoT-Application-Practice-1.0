package com.aquames.module.system.service;

import com.aquames.module.system.dto.RegisterDTO;

/**
 * 账号自助注册服务。
 */
public interface RegisterService {

    /**
     * 注册新账号：仅创建 sys_user 基础账号（状态正常），不分配任何角色。
     * 未分配角色的账号登录时会被认证服务拒绝，需由管理员在用户管理中分配角色后才能使用系统。
     */
    void register(RegisterDTO dto);
}
