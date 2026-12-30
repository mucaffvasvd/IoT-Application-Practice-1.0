package com.aquames.module.process.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 工序工站列表视图：工序工站关系 + 工序/工站/采集设备信息。
 */
@Data
public class ProcessStationVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long processId;
    private Long stationId;
    private Long equipmentId;
    private Integer collectMode;
    private Integer status;
    private String processCode;
    private String processName;
    private String stationCode;
    private String stationName;
    private Integer stationType;
    private String equipmentCode;
    private String equipmentName;
    private String equipmentType;
    private Integer equipmentStatus;
}