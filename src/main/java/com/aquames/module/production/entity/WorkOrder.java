package com.aquames.module.production.entity;

import com.aquames.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 生产工单实体，对应表 prod_work_order。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WorkOrder extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long woId;
    private String woNo;
    private Long orderId;
    private Long productId;
    private Long bomId;
    private Long routeId;
    private BigDecimal planQty;
    private BigDecimal finishedQty;
    private BigDecimal qualifiedQty;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime planStartTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime planEndTime;

    /** 0 草稿 / 1 已发布 / 2 生产中 / 3 已完工 / 4 已关闭 */
    private Integer woStatus;
    private Long publishBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime publishedTime;

    private String remark;
}
