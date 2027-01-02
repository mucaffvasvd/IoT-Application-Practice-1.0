package com.aquames.module.system.mapper;

import com.aquames.module.system.dto.UserQueryDTO;
import com.aquames.module.system.entity.SysUser;
import com.aquames.module.system.vo.OrgOptionVO;
import com.aquames.module.system.vo.UserVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户表 sys_user 数据访问。
 */
@Mapper
public interface SysUserMapper {

    SysUser selectByUserId(@Param("userId") Long userId);

    SysUser selectByUserName(@Param("userName") String userName);

    UserVO selectUserVoById(@Param("userId") Long userId);

    List<UserVO> selectUserList(UserQueryDTO query);

    int insertUser(SysUser user);

    int updateUser(SysUser user);

    int updateStatus(@Param("userId") Long userId, @Param("status") Integer status,
                     @Param("updateBy") String updateBy, @Param("updateTime") LocalDateTime updateTime);

    int resetPassword(@Param("userId") Long userId, @Param("password") String password,
                      @Param("pwdUpdateTime") LocalDateTime pwdUpdateTime,
                      @Param("updateBy") String updateBy, @Param("updateTime") LocalDateTime updateTime);

    int updateProfile(@Param("userId") Long userId, @Param("nickName") String nickName,
                      @Param("phone") String phone, @Param("email") String email,
                      @Param("updateBy") String updateBy, @Param("updateTime") LocalDateTime updateTime);

    int updateLoginInfo(@Param("userId") Long userId, @Param("loginIp") String loginIp,
                        @Param("loginTime") LocalDateTime loginTime);

    int deleteByUserId(@Param("userId") Long userId);

    int countByUserName(@Param("userName") String userName, @Param("excludeId") Long excludeId);

    int countByEmpNo(@Param("empNo") String empNo, @Param("excludeId") Long excludeId);

    int countOrgById(@Param("orgId") Long orgId);

    String selectOrgNameById(@Param("orgId") Long orgId);

    List<OrgOptionVO> selectOrgOptions();
}
