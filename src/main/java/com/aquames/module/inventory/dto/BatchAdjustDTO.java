package com.aquames.module.inventory.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 库存调整参数：修改可用数量/批次状态，并写入库存调整流水。
 */
@Data
public class BatchAdjustDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "批次不能为空")
    private Long batchId;

    @NotNull(message = "调整后可用数量不能为空")
    @DecimalMin(value = "0", message = "可用数量不能为负数")
    @Digits(integer = 10, fraction = 4, message = "可用数量超出范围")
    private BigDecimal qtyAvailable;

    @NotNull(message = "批次状态不能为空")
    @Min(value = 0, message = "批次状态非法")
    @Max(value = 3, message = "批次状态非法")
    private Integer status;

    @Size(max = 500, message = "备注不能超过 500 个字符")
    private String remark;
}