package com.aquames.module.base.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * BOM 明细行视图（含物料编码、名称、单位）。
 */
@Data
public class BomItemVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long itemId;
    private Long bomId;
    private Long materialId;
    private String materialCode;
    private String materialName;
    private Integer materialType;
    private String materialSpec;
    private String materialUnit;
    private BigDecimal qtyPer;
    private BigDecimal lossRate;
    private Integer seqNo;
    private String remark;
}