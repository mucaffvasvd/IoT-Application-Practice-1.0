package com.aquames.module.system.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户角色关联表 sys_user_role 数据访问。
 */
@Mapper
public interface SysUserRoleMapper {

    int deleteByUserId(@Param("userId") Long userId);

    int batchInsert(@Param("userId") Long userId, @Param("roleIds") List<Long> roleIds);

    List<Long> selectRoleIdsByUserId(@Param("userId") Long userId);

    int countByRoleId(@Param("roleId") Long roleId);
}
