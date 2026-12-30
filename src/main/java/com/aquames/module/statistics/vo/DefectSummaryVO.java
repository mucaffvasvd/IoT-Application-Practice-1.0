package com.aquames.module.statistics.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 残次品汇总行（视图 v_defect_summary）。
 */
@Data
public class DefectSummaryVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long woId;
    private String woNo;
    private String productName;
    private Long processId;
    private String processName;
    private String defectType;
    private BigDecimal defectQtyTotal;
    private Integer recordCount;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime latestReportTime;
}
