package com.aquames.module.statistics.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 批次追溯结果：批次基本信息 + 全部库存流水 + 领用该批次的工单。
 */
@Data
public class BatchTraceVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long batchId;
    private String batchNo;
    private String materialCode;
    private String materialName;
    private String unit;
    private String warehouse;
    private BigDecimal qtyIn;
    private BigDecimal qtyAvailable;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime inTime;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate expiryDate;

    private Integer status;
    private String supplier;
    private String remark;

    private List<TransactionItem> transactions = new ArrayList<>();
    private List<RelatedWorkOrder> relatedWorkOrders = new ArrayList<>();

    @Data
    public static class TransactionItem implements Serializable {
        private static final long serialVersionUID = 1L;
        private Long transId;
        private String transNo;
        private Integer bizType;
        private String bizNo;
        private BigDecimal qtyChange;
        private BigDecimal qtyBalance;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime transTime;

        private String operName;
        private String remark;
    }

    @Data
    public static class RelatedWorkOrder implements Serializable {
        private static final long serialVersionUID = 1L;
        private Long woId;
        private String woNo;
        private String orderNo;
        private String productName;
        private Integer woStatus;
        private BigDecimal qtyUsed;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime transTime;
    }
}
