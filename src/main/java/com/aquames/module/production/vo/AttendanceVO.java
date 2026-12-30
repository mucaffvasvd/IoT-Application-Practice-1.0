package com.aquames.module.production.vo;

import com.aquames.module.production.entity.Attendance;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 上岗记录列表视图。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AttendanceVO extends Attendance {

    private static final long serialVersionUID = 2L;

    private String empNo;
    private String empName;
    private String stationCode;
    private String stationName;
    private String woNo;
}
