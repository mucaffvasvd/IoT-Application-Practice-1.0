package com.aquames.module.system.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.framework.security.SecurityUtils;
import com.aquames.module.system.dto.RoleAuthDTO;
import com.aquames.module.system.dto.RoleQueryDTO;
import com.aquames.module.system.dto.RoleSaveDTO;
import com.aquames.module.system.entity.SysMenu;
import com.aquames.module.system.entity.SysRole;
import com.aquames.module.system.mapper.SysMenuMapper;
import com.aquames.module.system.mapper.SysRoleMapper;
import com.aquames.module.system.mapper.SysRoleMenuMapper;
import com.aquames.module.system.mapper.SysUserRoleMapper;
import com.aquames.module.system.service.MenuService;
import com.aquames.module.system.service.RoleService;
import com.aquames.module.system.vo.RoleAuthVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 角色与授权服务实现。
 */
@Service
public class RoleServiceImpl implements RoleService {

    private final SysRoleMapper roleMapper;
    private final SysRoleMenuMapper roleMenuMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysMenuMapper menuMapper;
    private final MenuService menuService;

    public RoleServiceImpl(SysRoleMapper roleMapper, SysRoleMenuMapper roleMenuMapper,
                           SysUserRoleMapper userRoleMapper, SysMenuMapper menuMapper,
                           MenuService menuService) {
        this.roleMapper = roleMapper;
        this.roleMenuMapper = roleMenuMapper;
        this.userRoleMapper = userRoleMapper;
        this.menuMapper = menuMapper;
        this.menuService = menuService;
    }

    @Override
    public PageResult<SysRole> pageRoles(RoleQueryDTO query) {
        query.setRoleName(trimToNull(query.getRoleName()));
        query.setRoleKey(trimToNull(query.getRoleKey()));
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<SysRole> list = roleMapper.selectRoleList(query);
        PageInfo<SysRole> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    public void addRole(RoleSaveDTO dto) {
        String roleKey = dto.getRoleKey().trim();
        if (roleMapper.countByRoleKey(roleKey, null) > 0) {
            throw new BusinessException("角色标识已存在");
        }
        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        SysRole role = new SysRole();
        role.setRoleKey(roleKey);
        role.setRoleName(dto.getRoleName().trim());
        role.setRoleSort(dto.getRoleSort() == null ? 0 : dto.getRoleSort());
        role.setDataScope(dto.getDataScope() == null ? 1 : dto.getDataScope());
        role.setStatus(dto.getStatus() == null ? Constants.STATUS_NORMAL : dto.getStatus());
        role.setRemark(trimToNull(dto.getRemark()));
        role.setCreateBy(operator);
        role.setCreateTime(now);
        role.setUpdateBy(operator);
        role.setUpdateTime(now);
        roleMapper.insertRole(role);
    }

    @Override
    public void updateRole(RoleSaveDTO dto) {
        if (dto.getRoleId() == null) {
            throw new BusinessException("角色ID不能为空");
        }
        SysRole existing = roleMapper.selectRoleById(dto.getRoleId());
        if (existing == null) {
            throw new BusinessException("角色不存在");
        }
        boolean builtinAdmin = Constants.ROLE_KEY_ADMIN.equals(existing.getRoleKey());
        String roleKey = dto.getRoleKey().trim();
        if (builtinAdmin) {
            // 内置管理员角色：标识、状态、数据范围固定，仅允许调整名称/排序/备注
            roleKey = Constants.ROLE_KEY_ADMIN;
            existing.setStatus(Constants.STATUS_NORMAL);
            existing.setDataScope(1);
        } else {
            if (roleMapper.countByRoleKey(roleKey, existing.getRoleId()) > 0) {
                throw new BusinessException("角色标识已存在");
            }
            existing.setRoleKey(roleKey);
            existing.setStatus(dto.getStatus() == null ? existing.getStatus() : dto.getStatus());
            existing.setDataScope(dto.getDataScope() == null ? existing.getDataScope() : dto.getDataScope());
        }
        existing.setRoleName(dto.getRoleName().trim());
        existing.setRoleSort(dto.getRoleSort() == null ? 0 : dto.getRoleSort());
        existing.setRemark(trimToNull(dto.getRemark()));
        existing.setUpdateBy(SecurityUtils.getCurrentUsername());
        existing.setUpdateTime(LocalDateTime.now());
        roleMapper.updateRole(existing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long roleId) {
        SysRole existing = roleMapper.selectRoleById(roleId);
        if (existing == null) {
            throw new BusinessException("角色不存在");
        }
        if (Constants.ROLE_KEY_ADMIN.equals(existing.getRoleKey())) {
            throw new BusinessException("内置管理员角色不允许删除");
        }
        if (userRoleMapper.countByRoleId(roleId) > 0) {
            throw new BusinessException("该角色已分配给用户，请先调整用户角色后再删除");
        }
        roleMenuMapper.deleteByRoleId(roleId);
        roleMapper.deleteRoleById(roleId);
    }

    @Override
    public RoleAuthVO getRoleAuth(Long roleId) {
        SysRole role = roleMapper.selectRoleById(roleId);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }
        RoleAuthVO vo = new RoleAuthVO();
        vo.setRoleId(role.getRoleId());
        vo.setRoleKey(role.getRoleKey());
        vo.setRoleName(role.getRoleName());
        vo.setTree(menuService.listMenuTree());
        vo.setCheckedIds(roleMenuMapper.selectMenuIdsByRoleId(roleId));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void authRole(RoleAuthDTO dto) {
        SysRole role = roleMapper.selectRoleById(dto.getRoleId());
        if (role == null) {
            throw new BusinessException("角色不存在");
        }
        if (Constants.ROLE_KEY_ADMIN.equals(role.getRoleKey())) {
            throw new BusinessException("内置管理员角色默认拥有全部权限，无需分配");
        }
        if (dto.getMenuIds() == null || dto.getMenuIds().isEmpty()) {
            throw new BusinessException("请至少勾选一个菜单或按钮权限");
        }
        Map<Long, SysMenu> menuMap = new HashMap<>();
        for (SysMenu menu : menuMapper.selectAllMenus()) {
            menuMap.put(menu.getMenuId(), menu);
        }
        LinkedHashSet<Long> effective = new LinkedHashSet<>();
        for (Long menuId : dto.getMenuIds()) {
            if (menuId == null) {
                continue;
            }
            if (!menuMap.containsKey(menuId)) {
                throw new BusinessException("包含无效的菜单ID：" + menuId);
            }
            // 自动补齐父级目录/菜单，保证用户侧边栏与权限树完整
            Long cursor = menuId;
            int guard = 0;
            while (cursor != null && cursor != 0L && guard++ < 20) {
                SysMenu node = menuMap.get(cursor);
                if (node == null) {
                    break;
                }
                effective.add(node.getMenuId());
                cursor = node.getParentId();
            }
        }
        if (effective.isEmpty()) {
            throw new BusinessException("请至少勾选一个菜单或按钮权限");
        }
        List<Long> menuIds = new ArrayList<>(effective);
        roleMenuMapper.deleteByRoleId(role.getRoleId());
        roleMenuMapper.batchInsert(role.getRoleId(), menuIds);
    }

    @Override
    public List<SysRole> listEnabledRoles() {
        return roleMapper.selectEnabledRoles();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String s = value.trim();
        return s.isEmpty() ? null : s;
    }
}
