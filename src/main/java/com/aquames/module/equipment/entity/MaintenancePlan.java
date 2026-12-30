package com.aquames.module.equipment.entity;

import com.aquames.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 设备保养计划实体，对应表 eqm_maintenance_plan。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MaintenancePlan extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long planId;
    private Long equipmentId;
    private String planName;
    private String content;
    /** 保养周期（天），必须大于 0 */
    private Integer cycleDays;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate lastDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate nextDate;

    private Long ownerId;
    /** 0 停用 / 1 启用 / 2 已到期 */
    private Integer status;
    private String remark;
}
