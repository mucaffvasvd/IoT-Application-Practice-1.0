package com.aquames.module.quality.entity;

import com.aquames.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 违规记录实体，对应表 qms_violation。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ViolationRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long violationId;
    private Long woId;
    /** 工站（bas_organization.org_id，org_type=5） */
    private Long stationId;
    private Long empId;
    private String violationType;
    private String violationDesc;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime violationTime;

    private Long recorderId;
    private String handleResult;
    /** 0 待处理 / 1 已处理 */
    private Integer status;
}
