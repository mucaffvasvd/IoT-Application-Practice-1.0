package com.aquames.module.process.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 路线工序分页查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RouteProcessQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private Long routeId;
    private Long processId;
    private Integer mustQc;
}