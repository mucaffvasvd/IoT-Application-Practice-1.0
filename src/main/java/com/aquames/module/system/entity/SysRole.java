package com.aquames.module.system.entity;

import com.aquames.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 角色实体，对应表 sys_role。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysRole extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long roleId;
    /** 角色标识，如 admin、planner，全表唯一 */
    private String roleKey;
    private String roleName;
    private Integer roleSort;
    /** 数据范围：1 全部 / 2 本部门及以下 / 3 本人 */
    private Integer dataScope;
    /** 0 正常 / 1 停用 */
    private Integer status;
    private String remark;
}
