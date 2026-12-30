package com.aquames.module.production.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 工单关联的异常工序记录视图（工单详情页质量记录展示）。
 */
@Data
public class WorkOrderAbnormalVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String processName;
    private String abnormalType;
    private String abnormalDesc;
    private String finderName;
    private String handlerName;
    private Integer handleStatus;
    private String handleResult;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime findTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime closeTime;
}

