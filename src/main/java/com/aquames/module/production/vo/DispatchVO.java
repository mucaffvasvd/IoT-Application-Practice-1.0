package com.aquames.module.production.vo;

import com.aquames.module.production.entity.Dispatch;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 派工任务列表视图：派工 + 工单/工序/工位/员工/派工人信息。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DispatchVO extends Dispatch {

    private static final long serialVersionUID = 2L;

    private Long woId;
    private String woNo;
    private String productName;
    private Long processId;
    private String processCode;
    private String processName;
    private Integer seqNo;
    private BigDecimal wopPlanQty;
    private BigDecimal wopFinishQty;
    private Integer wopStatus;
    private String stationCode;
    private String stationName;
    private String empNo;
    private String empName;
    private String dispatcherName;
}
