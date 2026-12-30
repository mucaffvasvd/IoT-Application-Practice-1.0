package com.aquames.module.system.mapper;

import com.aquames.module.system.dto.RoleQueryDTO;
import com.aquames.module.system.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色表 sys_role 数据访问。
 */
@Mapper
public interface SysRoleMapper {

    List<SysRole> selectRoleList(RoleQueryDTO query);

    SysRole selectRoleById(@Param("roleId") Long roleId);

    SysRole selectRoleByKey(@Param("roleKey") String roleKey);

    List<SysRole> selectEnabledRoles();

    List<SysRole> selectRolesByUserId(@Param("userId") Long userId);

    int insertRole(SysRole role);

    int updateRole(SysRole role);

    int deleteRoleById(@Param("roleId") Long roleId);

    int countByRoleKey(@Param("roleKey") String roleKey, @Param("excludeId") Long excludeId);

    int countByIds(@Param("ids") List<Long> ids);
}
