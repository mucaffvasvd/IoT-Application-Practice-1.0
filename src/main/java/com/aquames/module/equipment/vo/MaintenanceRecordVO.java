package com.aquames.module.equipment.vo;

import com.aquames.module.equipment.entity.MaintenanceRecord;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 保养记录视图：记录 + 设备/计划/执行人信息。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MaintenanceRecordVO extends MaintenanceRecord {

    private static final long serialVersionUID = 2L;

    private String equipmentCode;
    private String equipmentName;
    private String planName;
    private Integer cycleDays;
    private String executorNo;
    private String executorName;
}
