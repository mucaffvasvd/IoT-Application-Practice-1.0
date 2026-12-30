package com.aquames.module.inventory.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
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
import java.time.LocalDate;

/**
 * 入库登记参数：生成新批次并写入采购入库流水。
 */
@Data
public class BatchCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 批次号留空时自动生成 B+日期-序号 */
    @Size(max = 32, message = "批次号不能超过 32 个字符")
    private String batchNo;

    @NotNull(message = "物料不能为空")
    private Long materialId;

    @NotBlank(message = "仓库不能为空")
    @Size(max = 50, message = "仓库不能超过 50 个字符")
    private String warehouse;

    @NotNull(message = "入库数量不能为空")
    @DecimalMin(value = "0.0001", message = "入库数量必须大于 0")
    @Digits(integer = 10, fraction = 4, message = "入库数量超出范围")
    private BigDecimal qtyIn;

    /** 入库时间，格式 yyyy-MM-dd HH:mm 或 yyyy-MM-ddTHH:mm，留空取当前时间 */
    private String inTime;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate expiryDate;

    @Min(value = 0, message = "批次状态非法")
    @Max(value = 3, message = "批次状态非法")
    private Integer status;

    @Size(max = 100, message = "供应商不能超过 100 个字符")
    private String supplier;

    @Size(max = 500, message = "备注不能超过 500 个字符")
    private String remark;
}