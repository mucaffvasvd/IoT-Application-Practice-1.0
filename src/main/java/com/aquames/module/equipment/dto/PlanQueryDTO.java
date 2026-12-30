package com.aquames.module.equipment.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 设备保养计划分页查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PlanQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String planName;
    /** 设备编码或名称关键字 */
    private String equipmentKeyword;
    private Integer status;
}
