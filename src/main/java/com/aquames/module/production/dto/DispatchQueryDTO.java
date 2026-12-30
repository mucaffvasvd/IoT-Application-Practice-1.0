package com.aquames.module.production.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 派工任务分页查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DispatchQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String woNo;
    private String processName;
    private String empName;
    private Integer status;
    private Long woId;
}
