package com.aquames.module.production.vo;

import com.aquames.module.production.entity.WorkOrderProcess;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 工单工序列表视图。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WorkOrderProcessVO extends WorkOrderProcess {

    private static final long serialVersionUID = 2L;

    private String processCode;
    private String processName;
    private BigDecimal processStdHours;
    private Integer processIsQc;
}
