package com.aquames.module.quality.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 残次品分页查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DefectQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String defectNo;
    private String woNo;
    private String processName;
    private String empName;
    private String defectType;
    private Integer handleStatus;
    /** 上报日期起止（yyyy-MM-dd） */
    private String startDate;
    private String endDate;
}
