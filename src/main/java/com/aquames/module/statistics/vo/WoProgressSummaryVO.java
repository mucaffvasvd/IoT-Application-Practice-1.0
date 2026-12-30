package com.aquames.module.statistics.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 工单进度汇总卡片数据。
 */
@Data
public class WoProgressSummaryVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long totalWo;
    private Long producingCount;
    private Long completedCount;
    private BigDecimal totalPlanQty;
    private BigDecimal totalFinishedQty;
    private BigDecimal avgProgress;
}
