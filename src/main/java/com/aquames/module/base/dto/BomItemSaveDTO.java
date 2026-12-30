package com.aquames.module.base.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * BOM 明细行参数。
 */
@Data
public class BomItemSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "BOM 明细物料不能为空")
    private Long materialId;

    @NotNull(message = "单位用量不能为空")
    @DecimalMin(value = "0.0001", message = "单位用量必须大于 0")
    @Digits(integer = 8, fraction = 4, message = "单位用量最多 8 位整数、4 位小数")
    private BigDecimal qtyPer;

    @DecimalMin(value = "0", message = "损耗率不能小于 0")
    @DecimalMax(value = "100", message = "损耗率不能大于 100")
    @Digits(integer = 3, fraction = 2, message = "损耗率最多 3 位整数、2 位小数")
    private BigDecimal lossRate;

    @Min(value = 1, message = "投料顺序必须大于等于 1")
    private Integer seqNo;

    @Size(max = 500, message = "明细备注不能超过 500 个字符")
    private String remark;
}