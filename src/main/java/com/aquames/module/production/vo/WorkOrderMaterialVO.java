package com.aquames.module.production.vo;

import com.aquames.module.production.entity.WorkOrderMaterial;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 工单物料需求视图。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WorkOrderMaterialVO extends WorkOrderMaterial {

    private static final long serialVersionUID = 2L;

    private String materialCode;
    private String materialName;
    private String materialSpec;
    private String materialUnit;
}
