package com.aquames.module.production.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 生产工单分页查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WorkOrderQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String woNo;
    private String orderNo;
    private String productName;
    private Integer woStatus;
    private Long orderId;
}
