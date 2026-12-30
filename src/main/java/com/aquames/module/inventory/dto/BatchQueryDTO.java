package com.aquames.module.inventory.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 库存批次分页查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BatchQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /** 物料编码或名称关键字 */
    private String keyword;
    private String batchNo;
    private String warehouse;
    private Integer status;
    /** 入库日期起止（yyyy-MM-dd） */
    private String startDate;
    private String endDate;
}