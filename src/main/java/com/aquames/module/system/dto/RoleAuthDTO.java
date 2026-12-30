package com.aquames.module.system.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 角色菜单授权参数。
 */
@Data
public class RoleAuthDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "角色ID不能为空")
    private Long roleId;

    /** 勾选的菜单/按钮 ID 集合（父级目录由服务端自动补齐） */
    private List<Long> menuIds;
}
