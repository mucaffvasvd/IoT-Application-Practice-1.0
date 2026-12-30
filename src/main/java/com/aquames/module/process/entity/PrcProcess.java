package com.aquames.module.process.entity;

import com.aquames.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 工序实体，对应表 prc_process。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PrcProcess extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long processId;
    private String processCode;
    private String processName;
    private BigDecimal stdHours;
    /** 是否必检：0 否 / 1 是 */
    private Integer isQc;
    private Integer sortNo;
    /** 0 停用 / 1 启用 */
    private Integer status;
    private String remark;
}