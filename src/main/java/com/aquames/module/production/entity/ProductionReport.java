package com.aquames.module.production.entity;

import com.aquames.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 生产报工实体，对应表 prod_report。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ProductionReport extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long reportId;
    private Long woId;
    private Long woProcessId;
    private Long processId;
    private Long empId;
    private Long stationId;
    private Integer totalPieces;
    private Integer goodPieces;
    private Integer defectPieces;
    private BigDecimal weight;
    private Integer palletCount;
    private BigDecimal workHours;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reportTime;

    /** 1 手工 / 2 采集 / 3 补录 */
    private Integer source;
    private String remark;
}
