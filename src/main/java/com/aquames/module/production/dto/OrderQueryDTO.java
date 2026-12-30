package com.aquames.module.production.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 模拟订单分页查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OrderQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String orderNo;
    private String productName;
    private String customerName;
    private Integer orderStatus;
    private Integer source;
    /** 交货日期起止（yyyy-MM-dd） */
    private String startDate;
    private String endDate;
}
