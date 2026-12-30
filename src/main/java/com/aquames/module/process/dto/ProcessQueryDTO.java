package com.aquames.module.process.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 工序分页查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ProcessQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String processCode;
    private String processName;
    private Integer status;
    private Integer isQc;
}