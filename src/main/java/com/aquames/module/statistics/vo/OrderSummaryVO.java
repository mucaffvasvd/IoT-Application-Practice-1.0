package com.aquames.module.statistics.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 订单工单汇总行（视图 v_order_wo_summary）。
 */
@Data
public class OrderSummaryVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long orderId;
    private String orderNo;
    private String productName;
    private BigDecimal orderQty;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate deliveryDate;

    private Integer orderStatus;
    private Integer woCount;
    private Integer activeWoCount;
    private BigDecimal totalPlanQty;
    private BigDecimal totalFinishedQty;
    /** 平均完工率(%)，无工单时为 null */
    private BigDecimal avgProgress;
}
