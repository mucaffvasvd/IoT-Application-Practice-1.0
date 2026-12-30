package com.aquames.module.equipment.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 设备台账分页查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class EquipmentQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String equipmentCode;
    private String equipmentName;
    private String equipmentType;
    private Long orgId;
    private Integer status;
}