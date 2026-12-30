package com.aquames.module.equipment.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 故障上报分页查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FaultQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String faultNo;
    /** 设备编码或名称关键字 */
    private String equipmentKeyword;
    private Integer severity;
    private Integer status;
    /** 上报日期区间，格式 yyyy-MM-dd */
    private String startDate;
    private String endDate;
}
