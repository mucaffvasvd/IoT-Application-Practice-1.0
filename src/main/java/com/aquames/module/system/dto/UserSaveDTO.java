package com.aquames.module.system.dto;

import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;

/**
 * 用户新增/修改参数。
 */
@Data
public class UserSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 修改时必填，新增时忽略 */
    private Long userId;

    @NotBlank(message = "登录账号不能为空")
    @Pattern(regexp = "^[a-zA-Z0-9_]{3,32}$", message = "登录账号须为 3-32 位字母、数字或下划线")
    private String userName;

    @NotBlank(message = "用户姓名不能为空")
    @Size(max = 50, message = "用户姓名不能超过 50 个字符")
    private String nickName;

    @Size(max = 20, message = "工号不能超过 20 个字符")
    private String empNo;

    private Long orgId;

    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Email(message = "邮箱格式不正确")
    @Size(max = 64, message = "邮箱不能超过 64 个字符")
    private String email;

    /** 仅新增时使用；修改密码请使用重置密码功能 */
    @Size(max = 32, message = "密码长度不能超过 32 个字符")
    private String password;

    @Min(value = 0, message = "账号状态非法")
    @Max(value = 1, message = "账号状态非法")
    private Integer status;

    @Size(max = 500, message = "备注不能超过 500 个字符")
    private String remark;

    /** 角色 ID 列表 */
    private List<Long> roleIds;
}
