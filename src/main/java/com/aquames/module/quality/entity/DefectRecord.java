package com.aquames.module.quality.entity;

import com.aquames.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 残次品记录实体，对应表 qms_defect。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DefectRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long defectId;
    private String defectNo;
    private Long woId;
    private Long processId;
    private Long empId;
    private BigDecimal defectQty;
    private String defectType;
    private String handleMethod;
    /** 0 待处理 / 1 已处理 / 2 已报废 */
    private Integer handleStatus;
    private Long reporterId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reportTime;

    private String remark;
}
