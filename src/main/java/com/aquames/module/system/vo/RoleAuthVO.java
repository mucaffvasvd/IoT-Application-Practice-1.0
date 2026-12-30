package com.aquames.module.system.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 角色授权弹窗数据：完整菜单树 + 当前已分配菜单 ID。
 */
@Data
public class RoleAuthVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long roleId;
    private String roleKey;
    private String roleName;
    private List<MenuTreeVO> tree = new ArrayList<>();
    private List<Long> checkedIds = new ArrayList<>();
}
