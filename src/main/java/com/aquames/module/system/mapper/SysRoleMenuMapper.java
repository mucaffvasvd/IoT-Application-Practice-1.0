package com.aquames.module.system.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色菜单关联表 sys_role_menu 数据访问。
 */
@Mapper
public interface SysRoleMenuMapper {

    int deleteByRoleId(@Param("roleId") Long roleId);

    int deleteByMenuId(@Param("menuId") Long menuId);

    int batchInsert(@Param("roleId") Long roleId, @Param("menuIds") List<Long> menuIds);

    List<Long> selectMenuIdsByRoleId(@Param("roleId") Long roleId);
}
