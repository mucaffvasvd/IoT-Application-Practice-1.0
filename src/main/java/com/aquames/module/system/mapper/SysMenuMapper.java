package com.aquames.module.system.mapper;

import com.aquames.module.system.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜单权限表 sys_menu 数据访问。
 */
@Mapper
public interface SysMenuMapper {

    List<SysMenu> selectAllMenus();

    SysMenu selectMenuById(@Param("menuId") Long menuId);

    /** 用户通过启用角色获得的可见目录/菜单（M、C） */
    List<SysMenu> selectMenusByUserId(@Param("userId") Long userId);

    /** 全部启用且可见的目录/菜单（供超级管理员使用） */
    List<SysMenu> selectAllVisibleMenus();

    /** 用户权限标识（按启用角色汇总，去重） */
    List<String> selectPermsByUserId(@Param("userId") Long userId);

    int insertMenu(SysMenu menu);

    int updateMenu(SysMenu menu);

    int deleteMenuById(@Param("menuId") Long menuId);

    int countChildren(@Param("parentId") Long parentId);
}
