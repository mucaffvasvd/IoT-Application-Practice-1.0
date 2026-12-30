package com.aquames.module.system.service;

import com.aquames.common.PageResult;
import com.aquames.module.system.dto.RoleAuthDTO;
import com.aquames.module.system.dto.RoleQueryDTO;
import com.aquames.module.system.dto.RoleSaveDTO;
import com.aquames.module.system.entity.SysRole;
import com.aquames.module.system.vo.RoleAuthVO;

import java.util.List;

/**
 * 角色与授权服务。
 */
public interface RoleService {

    PageResult<SysRole> pageRoles(RoleQueryDTO query);

    void addRole(RoleSaveDTO dto);

    void updateRole(RoleSaveDTO dto);

    void deleteRole(Long roleId);

    /** 查询角色授权数据：完整菜单树 + 已分配菜单 ID */
    RoleAuthVO getRoleAuth(Long roleId);

    /** 保存角色授权（全量覆盖，父级目录由服务端自动补齐） */
    void authRole(RoleAuthDTO dto);

    List<SysRole> listEnabledRoles();
}
