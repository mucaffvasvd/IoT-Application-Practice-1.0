package com.aquames.module.quality.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 异常工序分页查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AbnormalQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String woNo;
    private String processName;
    private String abnormalType;
    private Integer handleStatus;
    /** 发现日期起止（yyyy-MM-dd） */
    private String startDate;
    private String endDate;
}
