package com.aquames.module.system.entity;

import com.aquames.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典数据实体，对应表 sys_dict_data。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysDictData extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long dictCode;
    private Integer dictSort;
    private String dictLabel;
    private String dictValue;
    private String dictType;
    /** 状态标签样式类名，如 text-bg-success */
    private String cssClass;
    /** 是否默认：0 否 / 1 是 */
    private String isDefault;
    /** 0 正常 / 1 停用 */
    private Integer status;
    private String remark;
}
