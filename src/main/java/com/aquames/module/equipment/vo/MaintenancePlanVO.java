package com.aquames.module.equipment.vo;

import com.aquames.module.equipment.entity.MaintenancePlan;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 保养计划视图：计划信息 + 设备/负责人信息。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MaintenancePlanVO extends MaintenancePlan {

    private static final long serialVersionUID = 2L;

    private String equipmentCode;
    private String equipmentName;
    private Integer equipmentStatus;
    private String ownerNo;
    private String ownerName;
}
