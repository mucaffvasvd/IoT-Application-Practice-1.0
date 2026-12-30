package com.aquames.module.production.entity;

import com.aquames.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 派工任务实体，对应表 prod_dispatch。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class Dispatch extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long dispatchId;
    private Long woProcessId;
    private Long stationId;
    private Long empId;
    private BigDecimal planQty;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dispatchTime;

    private Long dispatcherId;
    /** 0 待接单 / 1 进行中 / 2 已完成 / 3 已取消 */
    private Integer status;
    private String remark;
}
