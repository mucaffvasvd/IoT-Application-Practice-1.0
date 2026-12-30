package com.aquames.module.process.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 工序工站分页查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ProcessStationQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private Long processId;
    private Long stationId;
    private Integer collectMode;
    private Integer status;
}