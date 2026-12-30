package com.aquames.module.base.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 员工工位绑定分页查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class EmployeeStationQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String empNo;
    private String empName;
    private Long stationId;
    private String isPrimary;
}