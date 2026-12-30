package com.aquames.module.statistics.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 人员绩效汇总卡片。
 */
@Data
public class PerformanceSummaryVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer empCount;
    private Integer workingCount;
    private BigDecimal totalHours;
    private Long totalPieces;
    private Long goodPieces;
    private Long defectPieces;
    private BigDecimal defectQty;
    private BigDecimal avgYield;
}
