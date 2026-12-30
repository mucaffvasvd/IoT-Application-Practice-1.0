package com.aquames.module.quality.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 违规记录分页查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ViolationQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String woNo;
    /** 工站名称模糊查询 */
    private String stationName;
    private String empName;
    private String violationType;
    private Integer status;
    /** 违规日期起止（yyyy-MM-dd） */
    private String startDate;
    private String endDate;
}
