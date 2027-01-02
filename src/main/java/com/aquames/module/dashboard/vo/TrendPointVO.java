package com.aquames.module.dashboard.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 最近生产日报工趋势点（按有报工记录的日期聚合，最多 7 个生产日）。
 */
@Data
public class TrendPointVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;
    private Long totalPieces;
    private Long goodPieces;
    private Long defectPieces;
    private BigDecimal yieldRate;
}
