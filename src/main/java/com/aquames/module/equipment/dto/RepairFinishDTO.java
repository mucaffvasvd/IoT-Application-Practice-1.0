package com.aquames.module.equipment.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 提交维修报告并完工参数。
 */
@Data
public class RepairFinishDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "派工单不能为空")
    private Long repairId;

    @NotBlank(message = "维修报告未填写维修措施时不能完工")
    @Size(max = 500, message = "维修措施不能超过 500 个字符")
    private String repairMeasure;

    @Size(max = 200, message = "更换备件不能超过 200 个字符")
    private String replacedParts;

    @DecimalMin(value = "0", message = "维修工时不能为负数")
    @Digits(integer = 4, fraction = 2, message = "维修工时最多 4 位整数、2 位小数")
    private BigDecimal workHours;

    @NotBlank(message = "维修报告未填写处理结果时不能完工")
    @Size(max = 100, message = "维修结果不能超过 100 个字符")
    private String repairResult;

    @Size(max = 500, message = "备注不能超过 500 个字符")
    private String remark;
}
