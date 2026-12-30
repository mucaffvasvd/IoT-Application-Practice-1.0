package com.aquames.module.base.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 员工工位绑定视图。
 */
@Data
public class EmployeeStationVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long empId;
    private String empNo;
    private String empName;
    private String post;
    private String empOrgName;
    private Long stationId;
    private String stationCode;
    private String stationName;
    private String stationParentName;
    /** 1 主岗 / 0 兼岗 */
    private String isPrimary;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime bindTime;
}