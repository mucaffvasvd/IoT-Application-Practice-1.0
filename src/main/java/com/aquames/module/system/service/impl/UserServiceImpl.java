package com.aquames.module.system.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.framework.security.LoginUser;
import com.aquames.framework.security.SecurityUtils;
import com.aquames.module.system.dto.UserQueryDTO;
import com.aquames.module.system.dto.UserSaveDTO;
import com.aquames.module.system.entity.SysRole;
import com.aquames.module.system.entity.SysUser;
import com.aquames.module.system.mapper.SysRoleMapper;
import com.aquames.module.system.mapper.SysUserMapper;
import com.aquames.module.system.mapper.SysUserRoleMapper;
import com.aquames.module.system.service.UserService;
import com.aquames.module.system.vo.OrgOptionVO;
import com.aquames.module.system.vo.UserVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * 用户管理服务实现。
 */
@Service
public class UserServiceImpl implements UserService {

    /** 重置密码未指定时的默认密码 */
    private static final String DEFAULT_PASSWORD = "123456";

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserServiceImpl(SysUserMapper userMapper, SysUserRoleMapper userRoleMapper,
                           SysRoleMapper roleMapper, BCryptPasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.userRoleMapper = userRoleMapper;
        this.roleMapper = roleMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public PageResult<UserVO> pageUsers(UserQueryDTO query) {
        query.setUserName(trimToNull(query.getUserName()));
        query.setNickName(trimToNull(query.getNickName()));
        query.setPhone(trimToNull(query.getPhone()));
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<UserVO> list = userMapper.selectUserList(query);
        PageInfo<UserVO> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    public UserVO getUserById(Long userId) {
        UserVO vo = userMapper.selectUserVoById(userId);
        if (vo == null) {
            throw new BusinessException("用户不存在");
        }
        vo.setRoleIds(userRoleMapper.selectRoleIdsByUserId(userId));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addUser(UserSaveDTO dto) {
        String userName = dto.getUserName() == null ? "" : dto.getUserName().trim();
        if (userMapper.countByUserName(userName, null) > 0) {
            throw new BusinessException("登录账号已存在");
        }
        String empNo = trimToNull(dto.getEmpNo());
        if (empNo != null && userMapper.countByEmpNo(empNo, null) > 0) {
            throw new BusinessException("工号已被其他账号使用");
        }
        if (dto.getOrgId() != null && userMapper.countOrgById(dto.getOrgId()) == 0) {
            throw new BusinessException("所属组织不存在");
        }
        String rawPassword = dto.getPassword() == null ? "" : dto.getPassword().trim();
        if (rawPassword.isEmpty()) {
            throw new BusinessException("初始密码不能为空");
        }
        if (rawPassword.length() < 6 || rawPassword.length() > 32) {
            throw new BusinessException("密码长度为 6-32 位");
        }
        List<Long> roleIds = normalizeRoleIds(dto.getRoleIds());

        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        SysUser user = new SysUser();
        user.setUserName(userName);
        user.setNickName(dto.getNickName().trim());
        user.setEmpNo(empNo);
        user.setOrgId(dto.getOrgId());
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setPhone(trimToNull(dto.getPhone()));
        user.setEmail(trimToNull(dto.getEmail()));
        user.setStatus(dto.getStatus() == null ? Constants.STATUS_NORMAL : dto.getStatus());
        user.setPwdUpdateTime(now);
        user.setRemark(trimToNull(dto.getRemark()));
        user.setCreateBy(operator);
        user.setCreateTime(now);
        user.setUpdateBy(operator);
        user.setUpdateTime(now);
        userMapper.insertUser(user);
        userRoleMapper.batchInsert(user.getUserId(), roleIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(UserSaveDTO dto) {
        if (dto.getUserId() == null) {
            throw new BusinessException("用户ID不能为空");
        }
        SysUser existing = userMapper.selectByUserId(dto.getUserId());
        if (existing == null) {
            throw new BusinessException("用户不存在");
        }
        String empNo = trimToNull(dto.getEmpNo());
        if (empNo != null && userMapper.countByEmpNo(empNo, existing.getUserId()) > 0) {
            throw new BusinessException("工号已被其他账号使用");
        }
        if (dto.getOrgId() != null && userMapper.countOrgById(dto.getOrgId()) == 0) {
            throw new BusinessException("所属组织不存在");
        }

        Long currentUserId = currentUserId();
        boolean builtinAdmin = existing.getUserId() == Constants.ADMIN_USER_ID;
        existing.setNickName(dto.getNickName().trim());
        existing.setEmpNo(empNo);
        existing.setOrgId(dto.getOrgId());
        existing.setPhone(trimToNull(dto.getPhone()));
        existing.setEmail(trimToNull(dto.getEmail()));
        existing.setRemark(trimToNull(dto.getRemark()));
        if (builtinAdmin) {
            // 内置管理员账号保持启用，角色不变
            existing.setStatus(Constants.STATUS_NORMAL);
        } else {
            Integer status = dto.getStatus() == null ? existing.getStatus() : dto.getStatus();
            if (status != null && status == Constants.STATUS_DISABLED
                    && currentUserId != null && currentUserId.equals(existing.getUserId())) {
                throw new BusinessException("不能停用当前登录账号");
            }
            existing.setStatus(status);
        }
        existing.setUpdateBy(SecurityUtils.getCurrentUsername());
        existing.setUpdateTime(LocalDateTime.now());
        userMapper.updateUser(existing);

        if (!builtinAdmin) {
            List<Long> roleIds = normalizeRoleIds(dto.getRoleIds());
            userRoleMapper.deleteByUserId(existing.getUserId());
            userRoleMapper.batchInsert(existing.getUserId(), roleIds);
        }
    }

    @Override
    public void resetPassword(Long userId, String newPassword) {
        SysUser existing = userMapper.selectByUserId(userId);
        if (existing == null) {
            throw new BusinessException("用户不存在");
        }
        String pwd = newPassword == null || newPassword.trim().isEmpty() ? DEFAULT_PASSWORD : newPassword.trim();
        if (pwd.length() < 6 || pwd.length() > 32) {
            throw new BusinessException("密码长度为 6-32 位");
        }
        LocalDateTime now = LocalDateTime.now();
        userMapper.resetPassword(userId, passwordEncoder.encode(pwd), now,
                SecurityUtils.getCurrentUsername(), now);
    }

    @Override
    public void changeStatus(Long userId, Integer status) {
        if (userId == null || status == null || (status != 0 && status != 1)) {
            throw new BusinessException("参数不合法");
        }
        SysUser existing = userMapper.selectByUserId(userId);
        if (existing == null) {
            throw new BusinessException("用户不存在");
        }
        if (status == Constants.STATUS_DISABLED) {
            if (existing.getUserId() == Constants.ADMIN_USER_ID) {
                throw new BusinessException("内置管理员账号不允许停用");
            }
            Long currentUserId = currentUserId();
            if (currentUserId != null && currentUserId.equals(userId)) {
                throw new BusinessException("不能停用当前登录账号");
            }
        }
        LocalDateTime now = LocalDateTime.now();
        userMapper.updateStatus(userId, status, SecurityUtils.getCurrentUsername(), now);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long userId) {
        SysUser existing = userMapper.selectByUserId(userId);
        if (existing == null) {
            throw new BusinessException("用户不存在");
        }
        if (existing.getUserId() == Constants.ADMIN_USER_ID) {
            throw new BusinessException("内置管理员账号不允许删除");
        }
        Long currentUserId = currentUserId();
        if (currentUserId != null && currentUserId.equals(userId)) {
            throw new BusinessException("不能删除当前登录账号");
        }
        userRoleMapper.deleteByUserId(userId);
        userMapper.deleteByUserId(userId);
    }

    @Override
    public List<OrgOptionVO> listOrgOptions() {
        return userMapper.selectOrgOptions();
    }

    @Override
    public List<SysRole> listRoleOptions() {
        return roleMapper.selectEnabledRoles();
    }

    private List<Long> normalizeRoleIds(List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            throw new BusinessException("请至少为用户分配一个角色");
        }
        LinkedHashSet<Long> distinct = new LinkedHashSet<>();
        for (Long id : roleIds) {
            if (id != null) {
                distinct.add(id);
            }
        }
        if (distinct.isEmpty()) {
            throw new BusinessException("请至少为用户分配一个角色");
        }
        List<Long> ids = new ArrayList<>(distinct);
        if (roleMapper.countByIds(ids) != ids.size()) {
            throw new BusinessException("所选角色不存在或已被删除");
        }
        return ids;
    }

    private Long currentUserId() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        return loginUser == null ? null : loginUser.getUserId();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String s = value.trim();
        return s.isEmpty() ? null : s;
    }
}
