package com.aquames.module.system.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 操作日志分页查询条件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class LogQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String title;
    private String operName;
    private Integer businessType;
    private Integer status;
    /** yyyy-MM-dd（页面传入） */
    private String startDate;
    /** yyyy-MM-dd（页面传入） */
    private String endDate;
    /** 由 Service 解析后的查询起止时间（含当日 00:00:00 ~ 23:59:59） */
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
