package com.aquames.module.statistics.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 工单进度查询条件（视图 v_wo_progress）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WoProgressQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String woNo;
    private String orderNo;
    private String productName;
    private Integer woStatus;
}
