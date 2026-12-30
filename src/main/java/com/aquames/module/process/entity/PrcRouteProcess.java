package com.aquames.module.process.entity;

import com.aquames.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 路线工序实体，对应表 prc_route_process。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PrcRouteProcess extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long rpId;
    private Long routeId;
    private Long processId;
    private Integer seqNo;
    private BigDecimal stdHours;
    /** 是否必检：0 否 / 1 是 */
    private Integer mustQc;
    private String remark;
}