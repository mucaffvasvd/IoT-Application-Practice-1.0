package com.aquames.module.equipment.entity;

import com.aquames.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 设备派工维修单实体，对应表 eqm_repair_order。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RepairOrder extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long repairId;
    private String repairNo;
    private Long faultId;
    private Long repairerId;
    /** 派工人账号ID（sys_user.user_id） */
    private Long dispatchBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dispatchTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime finishTime;

    private String repairMeasure;
    private String replacedParts;
    private BigDecimal workHours;
    private String repairResult;
    /** 0 已派工 / 1 维修中 / 2 已完工 / 3 已关闭 */
    private Integer status;
    private String remark;
}
