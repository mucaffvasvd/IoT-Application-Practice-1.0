package com.aquames.module.statistics.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 残次品汇总查询条件（视图 v_defect_summary）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DefectSummaryQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String woNo;
    private String productName;
    private String processName;
    private String defectType;
}
