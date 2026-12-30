package com.aquames.module.production.entity;

import com.aquames.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 工单物料需求实体，对应表 prod_wo_material。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WorkOrderMaterial extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long womId;
    private Long woId;
    private Long materialId;
    private BigDecimal requiredQty;
    private BigDecimal allocatedQty;
    private BigDecimal shortageQty;
    /** 0 待备料 / 1 已备料 / 2 缺料 */
    private Integer status;
}
