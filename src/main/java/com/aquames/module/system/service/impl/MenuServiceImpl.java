package com.aquames.module.system.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.Constants;
import com.aquames.framework.security.SecurityUtils;
import com.aquames.module.system.dto.MenuSaveDTO;
import com.aquames.module.system.entity.SysMenu;
import com.aquames.module.system.mapper.SysMenuMapper;
import com.aquames.module.system.mapper.SysRoleMenuMapper;
import com.aquames.module.system.service.MenuService;
import com.aquames.module.system.vo.MenuTreeVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 菜单与权限服务实现。
 */
@Service
public class MenuServiceImpl implements MenuService {

    private final SysMenuMapper menuMapper;
    private final SysRoleMenuMapper roleMenuMapper;

    public MenuServiceImpl(SysMenuMapper menuMapper, SysRoleMenuMapper roleMenuMapper) {
        this.menuMapper = menuMapper;
        this.roleMenuMapper = roleMenuMapper;
    }

    @Override
    public List<MenuTreeVO> listMenuTree() {
        return buildTree(menuMapper.selectAllMenus(), false);
    }

    @Override
    public List<MenuTreeVO> listUserMenus(Long userId) {
        List<SysMenu> menus;
        if (userId != null && userId == Constants.ADMIN_USER_ID) {
            menus = menuMapper.selectAllVisibleMenus();
        } else {
            menus = menuMapper.selectMenusByUserId(userId);
        }
        return buildTree(menus, true);
    }

    @Override
    public void addMenu(MenuSaveDTO dto) {
        normalizeAndValidate(dto, null);
        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        SysMenu menu = new SysMenu();
        copy(dto, menu);
        menu.setCreateBy(operator);
        menu.setCreateTime(now);
        menu.setUpdateBy(operator);
        menu.setUpdateTime(now);
        menuMapper.insertMenu(menu);
    }

    @Override
    public void updateMenu(MenuSaveDTO dto) {
        if (dto.getMenuId() == null) {
            throw new BusinessException("菜单ID不能为空");
        }
        SysMenu existing = menuMapper.selectMenuById(dto.getMenuId());
        if (existing == null) {
            throw new BusinessException("菜单不存在");
        }
        normalizeAndValidate(dto, existing);
        copy(dto, existing);
        existing.setUpdateBy(SecurityUtils.getCurrentUsername());
        existing.setUpdateTime(LocalDateTime.now());
        menuMapper.updateMenu(existing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMenu(Long menuId) {
        SysMenu existing = menuMapper.selectMenuById(menuId);
        if (existing == null) {
            throw new BusinessException("菜单不存在");
        }
        if (menuMapper.countChildren(menuId) > 0) {
            throw new BusinessException("存在子菜单或按钮，请先删除下级后再删除");
        }
        roleMenuMapper.deleteByMenuId(menuId);
        menuMapper.deleteMenuById(menuId);
    }

    private void normalizeAndValidate(MenuSaveDTO dto, SysMenu existing) {
        String type = dto.getMenuType();
        long parentId = dto.getParentId() == null ? 0L : dto.getParentId();
        dto.setParentId(parentId);
        if (dto.getOrderNum() == null) {
            dto.setOrderNum(0);
        }
        String visible = StringUtils.hasText(dto.getVisible()) ? dto.getVisible().trim() : "0";
        String status = StringUtils.hasText(dto.getStatus()) ? dto.getStatus().trim() : "0";
        if (!"0".equals(visible) && !"1".equals(visible)) {
            throw new BusinessException("显示状态只能为 0（显示）或 1（隐藏）");
        }
        if (!"0".equals(status) && !"1".equals(status)) {
            throw new BusinessException("菜单状态只能为 0（正常）或 1（停用）");
        }
        dto.setVisible(visible);
        dto.setStatus(status);

        if (existing != null) {
            // 先校验类型变更：有子节点时禁止修改类型，避免后续上级校验给出误导提示
            if (!type.equals(existing.getMenuType()) && menuMapper.countChildren(existing.getMenuId()) > 0) {
                throw new BusinessException("存在子菜单或按钮，不能修改菜单类型");
            }
        }

        if ("M".equals(type)) {
            if (parentId != 0L) {
                throw new BusinessException("目录必须为顶级节点，上级只能选择根目录");
            }
        } else if ("C".equals(type)) {
            if (parentId == 0L) {
                throw new BusinessException("菜单必须挂在目录下，请选择上级目录");
            }
            SysMenu parent = menuMapper.selectMenuById(parentId);
            if (parent == null || !"M".equals(parent.getMenuType())) {
                throw new BusinessException("菜单的上级必须为目录（M）");
            }
        } else if ("F".equals(type)) {
            if (parentId == 0L) {
                throw new BusinessException("按钮必须挂在菜单下，请选择上级菜单");
            }
            SysMenu parent = menuMapper.selectMenuById(parentId);
            if (parent == null || !"C".equals(parent.getMenuType())) {
                throw new BusinessException("按钮的上级必须为菜单（C）");
            }
        } else {
            throw new BusinessException("菜单类型只能为 M（目录）、C（菜单）或 F（按钮）");
        }

        if (existing != null) {
            Long selfId = existing.getMenuId();
            if (parentId == selfId) {
                throw new BusinessException("上级菜单不能选择自身");
            }
            // 防止把父节点挂到自己的子孙节点下形成环
            Set<Long> visited = new HashSet<>();
            long cursor = parentId;
            while (cursor != 0L && visited.add(cursor)) {
                if (cursor == selfId) {
                    throw new BusinessException("上级菜单不能选择自身的子菜单");
                }
                SysMenu node = menuMapper.selectMenuById(cursor);
                if (node == null || node.getParentId() == null) {
                    break;
                }
                cursor = node.getParentId();
            }
        }

        String path = trimToNull(dto.getPath());
        String component = trimToNull(dto.getComponent());
        String perms = trimToNull(dto.getPerms());
        String icon = trimToNull(dto.getIcon());
        if ("M".equals(type)) {
            if (path == null) {
                throw new BusinessException("目录的路由地址不能为空");
            }
            component = null;
            perms = null;
        } else if ("C".equals(type)) {
            if (path == null) {
                throw new BusinessException("菜单的路由地址不能为空");
            }
            if (component == null) {
                throw new BusinessException("菜单的组件路径不能为空");
            }
            if (perms == null) {
                throw new BusinessException("菜单的权限标识不能为空");
            }
        } else { // F
            if (perms == null) {
                throw new BusinessException("按钮的权限标识不能为空");
            }
            path = null;
            component = null;
            icon = null;
        }
        dto.setPath(path);
        dto.setComponent(component);
        dto.setPerms(perms);
        dto.setIcon(icon);
        dto.setMenuName(dto.getMenuName().trim());
    }

    private void copy(MenuSaveDTO dto, SysMenu menu) {
        menu.setMenuName(dto.getMenuName());
        menu.setParentId(dto.getParentId());
        menu.setOrderNum(dto.getOrderNum());
        menu.setPath(dto.getPath());
        menu.setComponent(dto.getComponent());
        menu.setMenuType(dto.getMenuType());
        menu.setPerms(dto.getPerms());
        menu.setIcon(dto.getIcon());
        menu.setVisible(dto.getVisible());
        menu.setStatus(dto.getStatus());
    }

    private List<MenuTreeVO> buildTree(List<SysMenu> menus, boolean pruneEmptyDirs) {
        Map<Long, MenuTreeVO> map = new LinkedHashMap<>();
        for (SysMenu m : menus) {
            map.put(m.getMenuId(), toVO(m));
        }
        List<MenuTreeVO> roots = new ArrayList<>();
        for (MenuTreeVO node : map.values()) {
            Long pid = node.getParentId();
            if (pid == null || pid == 0L) {
                roots.add(node);
            } else {
                MenuTreeVO parent = map.get(pid);
                if (parent != null) {
                    parent.getChildren().add(node);
                } else if (!pruneEmptyDirs) {
                    roots.add(node);
                }
            }
        }
        sortTree(roots);
        if (pruneEmptyDirs) {
            pruneEmptyDirectories(roots);
        }
        return roots;
    }

    private MenuTreeVO toVO(SysMenu m) {
        MenuTreeVO vo = new MenuTreeVO();
        vo.setMenuId(m.getMenuId());
        vo.setParentId(m.getParentId());
        vo.setMenuName(m.getMenuName());
        vo.setOrderNum(m.getOrderNum());
        vo.setPath(m.getPath());
        vo.setComponent(m.getComponent());
        vo.setMenuType(m.getMenuType());
        vo.setPerms(m.getPerms());
        vo.setIcon(m.getIcon());
        vo.setVisible(m.getVisible());
        vo.setStatus(m.getStatus());
        return vo;
    }

    private void sortTree(List<MenuTreeVO> list) {
        Collections.sort(list, new Comparator<MenuTreeVO>() {
            @Override
            public int compare(MenuTreeVO a, MenuTreeVO b) {
                int oa = a.getOrderNum() == null ? 0 : a.getOrderNum();
                int ob = b.getOrderNum() == null ? 0 : b.getOrderNum();
                if (oa != ob) {
                    return Integer.compare(oa, ob);
                }
                long ia = a.getMenuId() == null ? 0L : a.getMenuId();
                long ib = b.getMenuId() == null ? 0L : b.getMenuId();
                return Long.compare(ia, ib);
            }
        });
        for (MenuTreeVO node : list) {
            sortTree(node.getChildren());
        }
    }

    private void pruneEmptyDirectories(List<MenuTreeVO> list) {
        Iterator<MenuTreeVO> it = list.iterator();
        while (it.hasNext()) {
            MenuTreeVO node = it.next();
            pruneEmptyDirectories(node.getChildren());
            if ("M".equals(node.getMenuType()) && node.getChildren().isEmpty()) {
                it.remove();
            }
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String s = value.trim();
        return s.isEmpty() ? null : s;
    }
}
