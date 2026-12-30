package com.aquames.module.system.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 菜单树节点：用于后台侧边栏动态菜单、菜单管理树表与角色授权树。
 */
@Data
public class MenuTreeVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long menuId;
    private Long parentId;
    private String menuName;
    private Integer orderNum;
    private String path;
    private String component;
    /** M 目录 / C 菜单 / F 按钮 */
    private String menuType;
    private String perms;
    private String icon;
    private String visible;
    private String status;
    private List<MenuTreeVO> children = new ArrayList<>();
}
