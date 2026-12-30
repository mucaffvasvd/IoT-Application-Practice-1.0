package com.aquames.module.production.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 某工单工序已报工汇总。
 */
@Data
public class ReportSumVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private BigDecimal finishQty = BigDecimal.ZERO;
    private BigDecimal goodQty = BigDecimal.ZERO;
    private BigDecimal defectQty = BigDecimal.ZERO;
}
