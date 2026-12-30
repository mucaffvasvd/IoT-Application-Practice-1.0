package com.aquames.module.process.dto;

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
 * 路线工序新增/修改参数。
 */
@Data
public class RouteProcessSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 修改时必填 */
    private Long rpId;

    @NotNull(message = "工艺路线不能为空")
    private Long routeId;

    @NotNull(message = "工序不能为空")
    private Long processId;

    @NotNull(message = "工序顺序号不能为空")
    @Min(value = 1, message = "工序顺序号必须大于等于 1")
    private Integer seqNo;

    @DecimalMin(value = "0", message = "标准工时不能为负数")
    @Digits(integer = 4, fraction = 2, message = "标准工时格式非法（最多 4 位整数、2 位小数）")
    private BigDecimal stdHours;

    @Min(value = 0, message = "是否必检取值非法")
    @Max(value = 1, message = "是否必检取值非法")
    private Integer mustQc;

    @Size(max = 500, message = "备注不能超过 500 个字符")
    private String remark;
}