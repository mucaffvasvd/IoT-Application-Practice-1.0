package com.aquames.module.statistics.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 人员绩效基础统计查询条件（时间范围、员工、班组/组织）。
 */
@Data
public class PerformanceQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 开始日期 yyyy-MM-dd（含） */
    private String startDate;
    /** 结束日期 yyyy-MM-dd（含） */
    private String endDate;
    /** 员工工号 / 姓名关键字 */
    private String empKeyword;
    /** 所属组织（车间/产线/班组）ID */
    private Long orgId;
}
