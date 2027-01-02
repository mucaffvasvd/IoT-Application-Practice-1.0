package com.aquames.module.system.controller;

import com.aquames.common.Constants;
import com.aquames.common.Result;
import com.aquames.framework.annotation.OperLog;
import com.aquames.module.system.dto.PasswordChangeDTO;
import com.aquames.module.system.dto.ProfileUpdateDTO;
import com.aquames.module.system.service.ProfileService;
import com.aquames.module.system.vo.UserVO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.validation.Valid;

/**
 * 个人信息管理控制器：所有登录用户可查看和修改本人基础资料、自助修改密码。
 */
@Controller
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/profile")
    public String page(Model model) {
        model.addAttribute("pageTitle", "个人信息");
        return "system/profile/list";
    }

    @GetMapping("/api/profile/info")
    @ResponseBody
    public Result<UserVO> info() {
        return Result.success(profileService.getCurrentProfile());
    }

    @PostMapping("/api/profile/update")
    @OperLog(title = "个人信息", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<UserVO> update(@Valid @RequestBody ProfileUpdateDTO dto) {
        return Result.success(profileService.updateProfile(dto));
    }

    @PostMapping("/api/profile/changePassword")
    @OperLog(title = "个人密码修改", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> changePassword(@Valid @RequestBody PasswordChangeDTO dto) {
        profileService.changePassword(dto);
        return Result.success();
    }
}
