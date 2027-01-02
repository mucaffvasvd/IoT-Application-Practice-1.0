package com.aquames.module.system.dto;

import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 个人中心-基础资料修改参数（账号、工号、角色由管理员维护，本人不可改）。
 */
@Data
public class ProfileUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "用户姓名不能为空")
    @Size(max = 50, message = "用户姓名不能超过 50 个字符")
    private String nickName;

    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Email(message = "邮箱格式不正确")
    @Size(max = 64, message = "邮箱不能超过 64 个字符")
    private String email;
}
