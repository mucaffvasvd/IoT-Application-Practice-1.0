package com.aquames.module.inventory.entity;

import com.aquames.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存流水实体，对应表 inv_transaction。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class InvTransaction extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long transId;
    private String transNo;
    private Long batchId;
    private Long materialId;
    /** 1 采购入库 / 2 工单出库 / 3 退料入库 / 4 库存调整 */
    private Integer bizType;
    private String bizNo;
    /** 入库为正、出库为负，≠0 */
    private BigDecimal qtyChange;
    /** 变动后结存 */
    private BigDecimal qtyBalance;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime transTime;

    private Long operatorId;
    private String remark;
}