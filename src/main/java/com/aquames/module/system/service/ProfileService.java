package com.aquames.module.system.service;

import com.aquames.module.system.dto.PasswordChangeDTO;
import com.aquames.module.system.dto.ProfileUpdateDTO;
import com.aquames.module.system.vo.UserVO;

/**
 * 个人信息管理 / 自助修改密码服务。
 */
public interface ProfileService {

    UserVO getCurrentProfile();

    UserVO updateProfile(ProfileUpdateDTO dto);

    void changePassword(PasswordChangeDTO dto);
}
