package com.aquames.module.production.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 上岗记录分页查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AttendanceQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /** 员工工号/姓名或卡号关键字 */
    private String keyword;
    private Long stationId;
    private Long woId;
    private Integer status;
    private Integer source;
    /** 上岗日期起止（yyyy-MM-dd） */
    private String startDate;
    private String endDate;
}
