package com.aquames.module.equipment.entity;

import com.aquames.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 设备保养记录实体，对应表 eqm_maintenance_record。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MaintenanceRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long recordId;
    private Long planId;
    private Long equipmentId;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate doneDate;

    private Long executorId;
    /** 合格 / 不合格 / 需复检 */
    private String result;
    private BigDecimal cost;
    private String remark;
}
