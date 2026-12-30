package com.aquames.module.production.vo;

import com.aquames.module.production.entity.ProductionReport;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 生产报工列表视图：报工 + 工单/工序/员工/工位/成品率。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ReportVO extends ProductionReport {

    private static final long serialVersionUID = 2L;

    private String woNo;
    private Integer woStatus;
    private String productName;
    private String processCode;
    private String processName;
    private String empNo;
    private String empName;
    private String stationCode;
    private String stationName;
    /** 成品率 = good_pieces / total_pieces * 100，总片数为 0 时为空 */
    private BigDecimal yieldRate;
}
