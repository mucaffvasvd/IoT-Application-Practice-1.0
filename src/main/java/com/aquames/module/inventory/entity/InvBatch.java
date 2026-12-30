package com.aquames.module.inventory.entity;

import com.aquames.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 库存批次实体，对应表 inv_batch。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class InvBatch extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long batchId;
    private String batchNo;
    private Long materialId;
    private String warehouse;
    private BigDecimal qtyIn;
    private BigDecimal qtyAvailable;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime inTime;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate expiryDate;

    /** 0 待检 / 1 合格 / 2 冻结 / 3 过期 */
    private Integer status;
    private String supplier;
    private String remark;
}