package com.aquames.module.system.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 角色菜单关联（纯关系表，无审计字段），对应表 sys_role_menu。
 */
@Data
public class SysRoleMenu implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long roleId;
    private Long menuId;
}
