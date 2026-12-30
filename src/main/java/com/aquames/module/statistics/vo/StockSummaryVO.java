package com.aquames.module.statistics.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 物料库存汇总统计卡片。
 */
@Data
public class StockSummaryVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long materialCount;
    private Long lowStockCount;
    private Long batchCount;
}
