package com.aquames.module.equipment.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 设备保养记录分页查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RecordQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /** 设备编码或名称关键字 */
    private String equipmentKeyword;
    private String planName;
    private String executorName;
    private String result;
    /** 保养日期区间，格式 yyyy-MM-dd */
    private String startDate;
    private String endDate;
}
