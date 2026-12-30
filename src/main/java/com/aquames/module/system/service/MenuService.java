package com.aquames.module.system.service;

import com.aquames.module.system.dto.MenuSaveDTO;
import com.aquames.module.system.vo.MenuTreeVO;

import java.util.List;

/**
 * 菜单与权限服务。
 */
public interface MenuService {

    /** 全部菜单树（含按钮，供菜单管理与角色授权使用） */
    List<MenuTreeVO> listMenuTree();

    /** 当前用户可见目录/菜单树（仅 M、C，且 visible=0、status=0） */
    List<MenuTreeVO> listUserMenus(Long userId);

    void addMenu(MenuSaveDTO dto);

    void updateMenu(MenuSaveDTO dto);

    void deleteMenu(Long menuId);
}
