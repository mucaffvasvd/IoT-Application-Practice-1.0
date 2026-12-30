package com.aquames.module.production.entity;

import com.aquames.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 工单工序实体，对应表 prod_wo_process。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WorkOrderProcess extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long wopId;
    private Long woId;
    private Long processId;
    private Integer seqNo;
    private BigDecimal planQty;
    private BigDecimal finishQty;
    private BigDecimal goodQty;
    private BigDecimal defectQty;
    /** 0 未开始 / 1 进行中 / 2 已完成 */
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
}
