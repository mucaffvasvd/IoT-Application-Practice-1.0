package com.aquames.module.inventory.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 库存流水分页查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TransactionQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String transNo;
    private String bizNo;
    /** 物料编码或名称关键字 */
    private String keyword;
    private String batchNo;
    private Integer bizType;
    /** 变动日期起止（yyyy-MM-dd） */
    private String startDate;
    private String endDate;
}