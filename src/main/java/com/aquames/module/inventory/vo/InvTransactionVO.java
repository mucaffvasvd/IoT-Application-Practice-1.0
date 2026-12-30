package com.aquames.module.inventory.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存流水视图：流水信息 + 批次号、物料、操作人名称。
 */
@Data
public class InvTransactionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long transId;
    private String transNo;
    private Long batchId;
    private String batchNo;
    private Long materialId;
    private String materialCode;
    private String materialName;
    private String materialUnit;
    /** 1 采购入库 / 2 工单出库 / 3 退料入库 / 4 库存调整 */
    private Integer bizType;
    private String bizNo;
    private BigDecimal qtyChange;
    private BigDecimal qtyBalance;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime transTime;

    private Long operatorId;
    private String operatorName;
    private String remark;
}