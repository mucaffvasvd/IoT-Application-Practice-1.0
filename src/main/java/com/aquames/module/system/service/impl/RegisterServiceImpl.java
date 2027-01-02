package com.aquames.module.system.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.Constants;
import com.aquames.common.Result;
import com.aquames.module.system.dto.RegisterDTO;
import com.aquames.module.system.entity.SysUser;
import com.aquames.module.system.mapper.SysUserMapper;
import com.aquames.module.system.service.RegisterService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 账号自助注册实现：BCrypt 加密存储密码，注册后默认无角色/无权限。
 */
@Service
public class RegisterServiceImpl implements RegisterService {

    private final SysUserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    public RegisterServiceImpl(SysUserMapper userMapper, BCryptPasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterDTO dto) {
        String userName = dto.getUserName() == null ? "" : dto.getUserName().trim();
        String nickName = dto.getNickName() == null ? "" : dto.getNickName().trim();
        String password = dto.getPassword() == null ? "" : dto.getPassword();
        String confirmPassword = dto.getConfirmPassword() == null ? "" : dto.getConfirmPassword();
        if (!password.equals(confirmPassword)) {
            throw new BusinessException("两次输入的密码不一致");
        }
        if (password.length() < 6 || password.length() > 32) {
            throw new BusinessException("密码长度为 6-32 位");
        }
        if (userMapper.countByUserName(userName, null) > 0) {
            throw new BusinessException(Result.CODE_CONFLICT, "登录账号已存在，请更换账号");
        }

        LocalDateTime now = LocalDateTime.now();
        SysUser user = new SysUser();
        user.setUserName(userName);
        user.setNickName(nickName);
        user.setPassword(passwordEncoder.encode(password));
        user.setPhone(trimToNull(dto.getPhone()));
        user.setEmail(trimToNull(dto.getEmail()));
        // 账号状态正常，但故意不写入 sys_user_role：未分配角色时认证服务会拒绝登录
        user.setStatus(Constants.STATUS_NORMAL);
        user.setPwdUpdateTime(now);
        user.setRemark("自助注册，待管理员分配角色权限");
        user.setCreateBy("register");
        user.setCreateTime(now);
        user.setUpdateBy("register");
        user.setUpdateTime(now);
        try {
            userMapper.insertUser(user);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(Result.CODE_CONFLICT, "登录账号已存在，请更换账号");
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
