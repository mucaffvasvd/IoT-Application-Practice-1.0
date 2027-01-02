package com.aquames.module.system.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.PasswordPolicy;
import com.aquames.common.Result;
import com.aquames.framework.security.LoginUser;
import com.aquames.framework.security.SecurityUtils;
import com.aquames.module.system.dto.PasswordChangeDTO;
import com.aquames.module.system.dto.ProfileUpdateDTO;
import com.aquames.module.system.entity.SysUser;
import com.aquames.module.system.mapper.SysUserMapper;
import com.aquames.module.system.service.ProfileService;
import com.aquames.module.system.vo.UserVO;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 个人信息管理服务实现：仅允许修改本人姓名、手机号、邮箱与密码，账号/工号/角色保持只读。
 */
@Service
public class ProfileServiceImpl implements ProfileService {

    private final SysUserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    public ProfileServiceImpl(SysUserMapper userMapper, BCryptPasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserVO getCurrentProfile() {
        Long userId = currentUserId();
        UserVO vo = userMapper.selectUserVoById(userId);
        if (vo == null) {
            throw new BusinessException(Result.CODE_NOT_FOUND, "当前用户不存在");
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO updateProfile(ProfileUpdateDTO dto) {
        Long userId = currentUserId();
        SysUser user = userMapper.selectByUserId(userId);
        if (user == null) {
            throw new BusinessException(Result.CODE_NOT_FOUND, "当前用户不存在");
        }
        LocalDateTime now = LocalDateTime.now();
        String operator = user.getUserName();
        userMapper.updateProfile(userId, dto.getNickName().trim(), trimToEmpty(dto.getPhone()),
                trimToEmpty(dto.getEmail()), operator, now);
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser != null) {
            loginUser.setNickName(dto.getNickName().trim());
        }
        return userMapper.selectUserVoById(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(PasswordChangeDTO dto) {
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessException("两次输入的新密码不一致");
        }
        if (dto.getNewPassword().equals(dto.getOldPassword())) {
            throw new BusinessException("新密码不能与原密码相同");
        }
        Long userId = currentUserId();
        SysUser user = userMapper.selectByUserId(userId);
        if (user == null) {
            throw new BusinessException(Result.CODE_NOT_FOUND, "当前用户不存在");
        }
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        PasswordPolicy.validate(dto.getNewPassword(), user.getUserName(), "新密码");
        LocalDateTime now = LocalDateTime.now();
        userMapper.resetPassword(userId, passwordEncoder.encode(dto.getNewPassword()), now, user.getUserName(), now);
    }

    private Long currentUserId() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null || loginUser.getUserId() == null) {
            throw new BusinessException(Result.CODE_UNAUTHORIZED, "未登录或会话已超时，请重新登录");
        }
        return loginUser.getUserId();
    }

    private static String trimToEmpty(String s) {
        return s == null ? "" : s.trim();
    }
}
