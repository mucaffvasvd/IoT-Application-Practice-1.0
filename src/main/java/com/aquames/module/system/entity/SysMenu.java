package com.aquames.module.system.entity;

import com.aquames.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 菜单权限实体，对应表 sys_menu。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysMenu extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long menuId;
    private String menuName;
    private Long parentId;
    private Integer orderNum;
    private String path;
    private String component;
    /** M 目录 / C 菜单 / F 按钮 */
    private String menuType;
    private String perms;
    private String icon;
    /** 显示状态：0 显示 / 1 隐藏 */
    private String visible;
    /** 状态：0 正常 / 1 停用 */
    private String status;
}
