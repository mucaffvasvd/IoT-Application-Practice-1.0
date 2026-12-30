package com.aquames.module.inventory.vo;

import com.aquames.module.inventory.entity.InvBatch;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 库存批次视图：批次信息 + 物料编码、名称、规格、单位。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class InvBatchVO extends InvBatch {

    private static final long serialVersionUID = 1L;

    private String materialCode;
    private String materialName;
    private Integer materialType;
    private String materialSpec;
    private String materialUnit;
}