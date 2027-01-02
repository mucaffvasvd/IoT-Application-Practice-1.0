package com.aquames.module.base.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 物料产品新增/修改参数。
 */
@Data
public class MaterialSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long materialId;

    @NotBlank(message = "物料编码不能为空")
    @Size(max = 32, message = "物料编码不能超过 32 个字符")
    private String materialCode;

    @NotBlank(message = "物料名称不能为空")
    @Size(max = 100, message = "物料名称不能超过 100 个字符")
    private String materialName;

    @NotNull(message = "物料类型不能为空")
    @Min(value = 1, message = "物料类型非法")
    @Max(value = 5, message = "物料类型非法（1 成品 / 2 半成品 / 3 原料 / 4 包材 / 5 备件）")
    private Integer materialType;

    @Size(max = 100, message = "规格不能超过 100 个字符")
    private String spec;

    @NotBlank(message = "计量单位不能为空")
    @Size(max = 10, message = "计量单位不能超过 10 个字符")
    private String unit;

    @Min(value = 0, message = "保质期天数不能为负数")
    private Integer shelfLifeDays;

    @DecimalMin(value = "0", message = "安全库存不能为负数")
    @Digits(integer = 10, fraction = 4, message = "安全库存超出范围")
    private BigDecimal safetyStock;

    @Min(value = 0, message = "状态非法")
    @Max(value = 1, message = "状态非法")
    private Integer status;

    @Size(max = 500, message = "备注不能超过 500 个字符")
    private String remark;
}