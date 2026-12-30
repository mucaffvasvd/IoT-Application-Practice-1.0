package com.aquames.module.statistics.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 残次品汇总统计卡片。
 */
@Data
public class DefectStatsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private BigDecimal totalDefectQty;
    private Long recordCount;
    private Long woCount;
    private Long defectTypeCount;
}
