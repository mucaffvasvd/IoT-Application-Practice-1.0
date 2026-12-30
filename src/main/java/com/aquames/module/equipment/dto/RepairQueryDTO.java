package com.aquames.module.equipment.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 派工维修单分页查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RepairQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String repairNo;
    private String faultNo;
    /** 设备编码或名称关键字 */
    private String equipmentKeyword;
    private Long repairerId;
    private Integer status;
}
