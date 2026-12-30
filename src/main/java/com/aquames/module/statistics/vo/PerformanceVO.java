package com.aquames.module.statistics.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 人员绩效基础统计行（不含工资计算）。
 */
@Data
public class PerformanceVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long empId;
    private String empNo;
    private String empName;
    private String post;
    private Long orgId;
    private String orgName;
    /** 时间范围内上岗记录数 */
    private Integer attendanceCount;
    /** 当前在岗（未下岗）记录数 */
    private Integer workingCount;
    /** 上岗时长(h)：已下岗取 work_hours，在岗中按当前时间折算 */
    private BigDecimal attendanceHours;
    /** 报工总片数 */
    private Long totalPieces;
    /** 报工成品片数 */
    private Long goodPieces;
    /** 报工残次片数 */
    private Long defectPieces;
    /** 残次品上报数量合计（qms_defect，按责任员工与上报时间统计） */
    private BigDecimal defectQty;
    /** 平均成品率(%) = 成品片数 ÷ 总片数 × 100，无报工为 null */
    private BigDecimal yieldRate;
}
