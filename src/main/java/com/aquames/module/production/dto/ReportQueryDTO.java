package com.aquames.module.production.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 生产报工分页查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ReportQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String woNo;
    private String processName;
    private String empName;
    private Long woId;
    private Integer source;
    /** 报工日期起止（yyyy-MM-dd） */
    private String startDate;
    private String endDate;
}
