package com.aquames.module.process.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 工艺路线分页查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RouteQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String routeCode;
    private String routeName;
    private String productName;
    private Long productId;
    private Integer status;
}