package com.aquames.module.statistics.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 工单进度行（视图 v_wo_progress）。
 */
@Data
public class WoProgressVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long woId;
    private String woNo;
    private String orderNo;
    private String productName;
    private BigDecimal planQty;
    private BigDecimal finishedQty;
    private BigDecimal qualifiedQty;
    /** 完工率(%)，已封顶 100 */
    private BigDecimal progressRate;
    private Integer processTotal;
    private Integer processDone;
    private Integer woStatus;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime planEndTime;
}
