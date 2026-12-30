package com.aquames.module.base.entity;

import com.aquames.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 物料产品实体，对应表 bas_material（成品、半成品、原料、包材统一档案）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BasMaterial extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long materialId;
    private String materialCode;
    private String materialName;
    /** 1 成品 / 2 半成品 / 3 原料 / 4 包材 */
    private Integer materialType;
    private String spec;
    private String unit;
    private Integer shelfLifeDays;
    private BigDecimal safetyStock;
    /** 0 停用 / 1 启用 */
    private Integer status;
    private String remark;
}