package com.aquames.module.system.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 角色分页查询条件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RoleQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String roleName;
    private String roleKey;
    private Integer status;
}
