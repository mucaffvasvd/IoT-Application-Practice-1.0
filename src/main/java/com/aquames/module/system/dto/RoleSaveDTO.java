package com.aquames.module.system.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 角色新增/修改参数。
 */
@Data
public class RoleSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long roleId;

    @NotBlank(message = "角色标识不能为空")
    @Pattern(regexp = "^[a-zA-Z][a-zA-Z0-9_]{1,31}$", message = "角色标识须为 2-32 位字母、数字或下划线，且以字母开头")
    private String roleKey;

    @NotBlank(message = "角色名称不能为空")
    @Size(max = 50, message = "角色名称不能超过 50 个字符")
    private String roleName;

    @Min(value = 0, message = "显示顺序不能小于 0")
    private Integer roleSort;

    @Min(value = 1, message = "数据范围非法")
    @Max(value = 3, message = "数据范围非法")
    private Integer dataScope;

    @Min(value = 0, message = "角色状态非法")
    @Max(value = 1, message = "角色状态非法")
    private Integer status;

    @Size(max = 500, message = "备注不能超过 500 个字符")
    private String remark;
}
