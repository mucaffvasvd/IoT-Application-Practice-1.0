package com.aquames.module.equipment.entity;

import com.aquames.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 设备故障上报实体，对应表 eqm_fault_report。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FaultReport extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long faultId;
    private String faultNo;
    private Long equipmentId;
    private String faultDesc;
    /** 1 一般 / 2 重要 / 3 紧急 */
    private Integer severity;
    private Long reporterId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reportTime;

    /** 0 待派工 / 1 已派工 / 2 维修中 / 3 已完工 / 4 已关闭 */
    private Integer status;
    private String remark;
}
