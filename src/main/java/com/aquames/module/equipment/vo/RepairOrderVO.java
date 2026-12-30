package com.aquames.module.equipment.vo;

import com.aquames.module.equipment.entity.RepairOrder;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 派工维修单视图：维修单 + 故障单 + 设备/维修人/派工人信息。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RepairOrderVO extends RepairOrder {

    private static final long serialVersionUID = 2L;

    private String faultNo;
    private String faultDesc;
    private Integer faultSeverity;
    private Integer faultStatus;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reportTime;

    private Long equipmentId;
    private String equipmentCode;
    private String equipmentName;

    private String reporterName;
    private String repairerNo;
    private String repairerName;
    private String dispatchByName;
}
