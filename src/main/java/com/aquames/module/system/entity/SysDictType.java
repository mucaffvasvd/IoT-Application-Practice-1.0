package com.aquames.module.system.entity;

import com.aquames.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典类型实体，对应表 sys_dict_type。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysDictType extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long dictId;
    private String dictName;
    private String dictType;
    /** 0 正常 / 1 停用 */
    private Integer status;
    private String remark;
}
