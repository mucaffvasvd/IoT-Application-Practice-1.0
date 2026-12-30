package com.aquames.module.equipment.vo;

import com.aquames.module.equipment.entity.FaultReport;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 故障上报视图：故障单 + 设备/上报人信息。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FaultVO extends FaultReport {

    private static final long serialVersionUID = 2L;

    private String equipmentCode;
    private String equipmentName;
    private String equipmentType;
    private String orgName;
    private Integer equipmentStatus;
    private String reporterNo;
    private String reporterName;
}
