package com.aquames.module.system.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户角色关联（纯关系表，无审计字段），对应表 sys_user_role。
 */
@Data
public class SysUserRole implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long userId;
    private Long roleId;
}
