package com.aquames.module.system.service;

import com.aquames.common.PageResult;
import com.aquames.module.system.dto.UserQueryDTO;
import com.aquames.module.system.dto.UserSaveDTO;
import com.aquames.module.system.entity.SysRole;
import com.aquames.module.system.vo.OrgOptionVO;
import com.aquames.module.system.vo.UserVO;

import java.util.List;

/**
 * 用户管理服务。
 */
public interface UserService {

    PageResult<UserVO> pageUsers(UserQueryDTO query);

    UserVO getUserById(Long userId);

    void addUser(UserSaveDTO dto);

    void updateUser(UserSaveDTO dto);

    /** 重置密码为指定的强密码（8-32 位，需包含字母和数字，不允许常见弱口令） */
    void resetPassword(Long userId, String newPassword);

    void changeStatus(Long userId, Integer status);

    void deleteUser(Long userId);

    List<OrgOptionVO> listOrgOptions();

    List<SysRole> listRoleOptions();
}
