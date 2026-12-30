package com.aquames.module.production.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 工单关联的残次品记录视图（工单详情页质量记录展示）。
 */
@Data
public class WorkOrderDefectVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String defectNo;
    private String processName;
    private String empName;
    private BigDecimal defectQty;
    private String defectType;
    private String handleMethod;
    private Integer handleStatus;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reportTime;

    private String remark;
}
