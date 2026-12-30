package com.aquames.module.base.entity;

import com.aquames.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * BOM 明细实体，对应表 bas_bom_item。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BasBomItem extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long itemId;
    private Long bomId;
    private Long materialId;
    /** 单位产品净用量，>0 */
    private BigDecimal qtyPer;
    /** 损耗率（%），0~100 */
    private BigDecimal lossRate;
    private Integer seqNo;
    private String remark;
}