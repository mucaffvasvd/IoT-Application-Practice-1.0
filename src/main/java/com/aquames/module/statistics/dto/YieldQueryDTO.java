package com.aquames.module.statistics.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 切片成品率统计查询条件（按员工、工单、日期区间过滤视图 v_emp_yield）。
 */
@Data
public class YieldQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 开始日期 yyyy-MM-dd（含），作用于 report_date */
    private String startDate;
    /** 结束日期 yyyy-MM-dd（含），作用于 report_date */
    private String endDate;
    private Long empId;
    private Long woId;
}
