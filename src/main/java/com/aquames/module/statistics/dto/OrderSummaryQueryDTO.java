package com.aquames.module.statistics.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 订单工单汇总查询条件（视图 v_order_wo_summary）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OrderSummaryQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String orderNo;
    private String productName;
    private Integer orderStatus;
}
