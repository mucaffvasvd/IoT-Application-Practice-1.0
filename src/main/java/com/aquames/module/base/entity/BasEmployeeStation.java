package com.aquames.module.base.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 员工工位绑定实体，对应表 bas_employee_station（联合主键 emp_id + station_id）。
 */
@Data
public class BasEmployeeStation implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long empId;
    private Long stationId;
    /** 1 主岗 / 0 兼岗 */
    private String isPrimary;
    private LocalDateTime bindTime;
}