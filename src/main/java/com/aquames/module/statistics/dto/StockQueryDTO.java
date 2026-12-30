package com.aquames.module.statistics.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 物料库存汇总查询条件（视图 v_material_stock）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class StockQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /** 物料编码 / 名称关键字 */
    private String keyword;
    /** 库存状态：正常 / 低于安全库存 */
    private String stockFlag;
}
