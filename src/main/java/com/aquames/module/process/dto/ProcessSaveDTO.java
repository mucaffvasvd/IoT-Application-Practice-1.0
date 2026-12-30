package com.aquames.module.process.dto;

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
 * 工序新增/修改参数。
 */
@Data
public class ProcessSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long processId;

    @NotBlank(message = "工序编码不能为空")
    @Size(max = 20, message = "工序编码不能超过 20 个字符")
    private String processCode;

    @NotBlank(message = "工序名称不能为空")
    @Size(max = 50, message = "工序名称不能超过 50 个字符")
    private String processName;

    @NotNull(message = "标准工时不能为空")
    @DecimalMin(value = "0", message = "标准工时不能为负数")
    @Digits(integer = 4, fraction = 2, message = "标准工时格式非法（最多 4 位整数、2 位小数）")
    private BigDecimal stdHours;

    @Min(value = 0, message = "是否必检取值非法")
    @Max(value = 1, message = "是否必检取值非法")
    private Integer isQc;

    @Min(value = 0, message = "显示顺序不能为负数")
    private Integer sortNo;

    @Min(value = 0, message = "状态非法")
    @Max(value = 1, message = "状态非法")
    private Integer status;

    @Size(max = 500, message = "备注不能超过 500 个字符")
    private String remark;
}