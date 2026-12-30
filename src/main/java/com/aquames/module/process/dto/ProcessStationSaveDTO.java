package com.aquames.module.process.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 工序工站新增/修改参数（processId + stationId 为联合主键，修改时不可更换）。
 */
@Data
public class ProcessStationSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "工序不能为空")
    private Long processId;

    @NotNull(message = "工站不能为空")
    private Long stationId;

    /** 采集设备，可空 */
    private Long equipmentId;

    @NotNull(message = "采集方式不能为空")
    @Min(value = 0, message = "采集方式非法")
    @Max(value = 3, message = "采集方式非法")
    private Integer collectMode;

    @Min(value = 0, message = "状态非法")
    @Max(value = 1, message = "状态非法")
    private Integer status;
}