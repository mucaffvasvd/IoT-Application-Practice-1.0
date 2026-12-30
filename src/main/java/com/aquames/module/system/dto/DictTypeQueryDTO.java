package com.aquames.module.system.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典类型分页查询条件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DictTypeQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String dictName;
    private String dictType;
    private Integer status;
}
