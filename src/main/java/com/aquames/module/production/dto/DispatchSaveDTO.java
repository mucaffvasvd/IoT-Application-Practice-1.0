package com.aquames.module.production.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 派工任务新增/修改参数。
 */
@Data
public class DispatchSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long dispatchId;

    @NotNull(message = "工单工序不能为空")
    private Long woProcessId;

    @NotNull(message = "工位不能为空")
    private Long stationId;

    @NotNull(message = "员工不能为空")
    private Long empId;

    @NotNull(message = "派工数量不能为空")
    @DecimalMin(value = "0.0001", message = "派工数量必须大于 0")
    private BigDecimal planQty;

    @Min(value = 0, message = "派工状态非法")
    @Max(value = 3, message = "派工状态非法")
    private Integer status;

    @Size(max = 500, message = "备注不能超过 500 个字符")
    private String remark;
}
