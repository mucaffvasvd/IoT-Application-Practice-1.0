package com.aquames.module.equipment.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 执行保养（登记保养记录并推进计划周期）参数。
 */
@Data
public class PlanExecuteDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "保养计划不能为空")
    private Long planId;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate doneDate;

    /** 执行人；为空时取当前登录账号绑定的在职员工 */
    private Long executorId;

    @NotBlank(message = "保养结果不能为空")
    @Size(max = 50, message = "保养结果不能超过 50 个字符")
    private String result;

    @DecimalMin(value = "0", message = "保养费用不能为负数")
    @Digits(integer = 8, fraction = 2, message = "保养费用最多 8 位整数、2 位小数")
    private BigDecimal cost;

    @Size(max = 500, message = "备注不能超过 500 个字符")
    private String remark;
}
