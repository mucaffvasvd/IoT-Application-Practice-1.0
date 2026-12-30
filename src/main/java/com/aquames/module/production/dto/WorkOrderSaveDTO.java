package com.aquames.module.production.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 生产工单草稿新增/修改参数。
 */
@Data
public class WorkOrderSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long woId;

    @NotNull(message = "来源订单不能为空")
    private Long orderId;

    @NotNull(message = "BOM 不能为空")
    private Long bomId;

    @NotNull(message = "工艺路线不能为空")
    private Long routeId;

    @NotNull(message = "计划数量不能为空")
    @DecimalMin(value = "0.0001", message = "计划数量必须大于 0")
    private BigDecimal planQty;

    @NotBlank(message = "计划开工时间不能为空")
    private String planStartTime;

    @NotBlank(message = "计划完工时间不能为空")
    private String planEndTime;

    @Size(max = 500, message = "备注不能超过 500 个字符")
    private String remark;
}
