package com.aquames.module.statistics.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 订单工单汇总统计卡片。
 */
@Data
public class OrderStatsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long orderCount;
    private Long producingCount;
    private Long completedCount;
    private BigDecimal totalOrderQty;
    private BigDecimal totalFinishedQty;
    private BigDecimal avgProgress;
}
