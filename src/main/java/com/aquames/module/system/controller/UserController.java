package com.aquames.module.system.controller;

import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.common.Result;
import com.aquames.framework.annotation.OperLog;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.system.dto.UserQueryDTO;
import com.aquames.module.system.dto.UserSaveDTO;
import com.aquames.module.system.entity.SysRole;
import com.aquames.module.system.service.UserService;
import com.aquames.module.system.vo.OrgOptionVO;
import com.aquames.module.system.vo.UserVO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.validation.Valid;
import java.util.List;

/**
 * 用户管理控制器：页面 /system/user，接口 /api/system/user/*。
 */
@Controller
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/system/user")
    @RequiresPerm("system:user:list")
    public String page(Model model) {
        model.addAttribute("pageTitle", "用户管理");
        return "system/user/list";
    }

    @GetMapping("/api/system/user/page")
    @RequiresPerm("system:user:list")
    @ResponseBody
    public Result<PageResult<UserVO>> pageData(UserQueryDTO query) {
        return Result.success(userService.pageUsers(query));
    }

    @GetMapping("/api/system/user/{userId}")
    @RequiresPerm("system:user:list")
    @ResponseBody
    public Result<UserVO> detail(@PathVariable("userId") Long userId) {
        return Result.success(userService.getUserById(userId));
    }

    @GetMapping("/api/system/user/orgOptions")
    @RequiresPerm("system:user:list")
    @ResponseBody
    public Result<List<OrgOptionVO>> orgOptions() {
        return Result.success(userService.listOrgOptions());
    }

    @GetMapping("/api/system/user/roleOptions")
    @RequiresPerm("system:user:list")
    @ResponseBody
    public Result<List<SysRole>> roleOptions() {
        return Result.success(userService.listRoleOptions());
    }

    @PostMapping("/api/system/user/add")
    @RequiresPerm("system:user:add")
    @OperLog(title = "用户管理", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<Void> add(@Valid @RequestBody UserSaveDTO dto) {
        userService.addUser(dto);
        return Result.success();
    }

    @PostMapping("/api/system/user/edit")
    @RequiresPerm("system:user:edit")
    @OperLog(title = "用户管理", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> edit(@Valid @RequestBody UserSaveDTO dto) {
        userService.updateUser(dto);
        return Result.success();
    }

    @PostMapping("/api/system/user/resetPwd")
    @RequiresPerm("system:user:resetPwd")
    @OperLog(title = "用户管理-重置密码", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> resetPwd(@RequestParam("userId") Long userId,
                                 @RequestParam(value = "password", required = false) String password) {
        userService.resetPassword(userId, password);
        return Result.success();
    }

    @PostMapping("/api/system/user/changeStatus")
    @RequiresPerm("system:user:edit")
    @OperLog(title = "用户管理-状态变更", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> changeStatus(@RequestParam("userId") Long userId,
                                     @RequestParam("status") Integer status) {
        userService.changeStatus(userId, status);
        return Result.success();
    }

    @PostMapping("/api/system/user/delete")
    @RequiresPerm("system:user:delete")
    @OperLog(title = "用户管理", businessType = Constants.LOG_BIZ_DELETE)
    @ResponseBody
    public Result<Void> delete(@RequestParam("userId") Long userId) {
        userService.deleteUser(userId);
        return Result.success();
    }
}
