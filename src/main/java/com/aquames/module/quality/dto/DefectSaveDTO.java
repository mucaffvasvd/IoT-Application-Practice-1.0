package com.aquames.module.quality.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 残次品登记参数。
 */
@Data
public class DefectSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "工单不能为空")
    private Long woId;

    @NotNull(message = "工序不能为空")
    private Long processId;

    @NotNull(message = "责任员工不能为空")
    private Long empId;

    @NotNull(message = "残次品数量不能为空")
    @DecimalMin(value = "0.0001", message = "残次品数量必须大于 0")
    @Digits(integer = 10, fraction = 4, message = "残次品数量最多 10 位整数、4 位小数")
    private BigDecimal defectQty;

    @NotBlank(message = "缺陷类型不能为空")
    @Size(max = 50, message = "缺陷类型不能超过 50 个字符")
    private String defectType;

    @NotBlank(message = "处理方式不能为空")
    @Size(max = 100, message = "处理方式不能超过 100 个字符")
    private String handleMethod;

    /** 上报人；为空时取当前登录账号绑定的在职员工 */
    private Long reporterId;

    /** 上报时间，缺省当前时间；支持 yyyy-MM-dd HH:mm[:ss] 或 ISO 本地时间 */
    private String reportTime;

    @Size(max = 500, message = "备注不能超过 500 个字符")
    private String remark;
}
