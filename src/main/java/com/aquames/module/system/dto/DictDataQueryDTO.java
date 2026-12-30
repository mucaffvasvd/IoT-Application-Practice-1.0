package com.aquames.module.system.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典数据分页查询条件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DictDataQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String dictType;
    private String dictLabel;
    private Integer status;
}
