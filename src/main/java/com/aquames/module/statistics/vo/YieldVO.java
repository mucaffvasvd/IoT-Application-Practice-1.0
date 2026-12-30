package com.aquames.module.statistics.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 切片成品率明细行（视图 v_emp_yield）。
 */
@Data
public class YieldVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long empId;
    private String empNo;
    private String empName;
    private Long woId;
    private String woNo;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate reportDate;

    private Integer totalPieces;
    private Integer goodPieces;
    private Integer defectPieces;
    /** 成品率(%) = 成品片数 ÷ 总片数 × 100，保留 2 位小数 */
    private BigDecimal yieldRate;
}
