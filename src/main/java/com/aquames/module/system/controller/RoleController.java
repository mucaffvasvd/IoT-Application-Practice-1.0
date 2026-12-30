package com.aquames.module.system.controller;

import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.common.Result;
import com.aquames.framework.annotation.OperLog;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.system.dto.RoleAuthDTO;
import com.aquames.module.system.dto.RoleQueryDTO;
import com.aquames.module.system.dto.RoleSaveDTO;
import com.aquames.module.system.entity.SysRole;
import com.aquames.module.system.service.RoleService;
import com.aquames.module.system.vo.RoleAuthVO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.validation.Valid;

/**
 * 角色管理控制器：页面 /system/role，接口 /api/system/role/*。
 */
@Controller
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @GetMapping("/system/role")
    @RequiresPerm("system:role:list")
    public String page(Model model) {
        model.addAttribute("pageTitle", "角色管理");
        return "system/role/list";
    }

    @GetMapping("/api/system/role/page")
    @RequiresPerm("system:role:list")
    @ResponseBody
    public Result<PageResult<SysRole>> pageData(RoleQueryDTO query) {
        return Result.success(roleService.pageRoles(query));
    }

    @PostMapping("/api/system/role/add")
    @RequiresPerm("system:role:add")
    @OperLog(title = "角色管理", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<Void> add(@Valid @RequestBody RoleSaveDTO dto) {
        roleService.addRole(dto);
        return Result.success();
    }

    @PostMapping("/api/system/role/edit")
    @RequiresPerm("system:role:edit")
    @OperLog(title = "角色管理", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> edit(@Valid @RequestBody RoleSaveDTO dto) {
        roleService.updateRole(dto);
        return Result.success();
    }

    @PostMapping("/api/system/role/delete")
    @RequiresPerm("system:role:delete")
    @OperLog(title = "角色管理", businessType = Constants.LOG_BIZ_DELETE)
    @ResponseBody
    public Result<Void> delete(@RequestParam("roleId") Long roleId) {
        roleService.deleteRole(roleId);
        return Result.success();
    }

    @GetMapping("/api/system/role/menuTree")
    @RequiresPerm("system:role:auth")
    @ResponseBody
    public Result<RoleAuthVO> menuTree(@RequestParam("roleId") Long roleId) {
        return Result.success(roleService.getRoleAuth(roleId));
    }

    @PostMapping("/api/system/role/auth")
    @RequiresPerm("system:role:auth")
    @OperLog(title = "角色授权", businessType = Constants.LOG_BIZ_AUTH)
    @ResponseBody
    public Result<Void> auth(@Valid @RequestBody RoleAuthDTO dto) {
        roleService.authRole(dto);
        return Result.success();
    }
}
