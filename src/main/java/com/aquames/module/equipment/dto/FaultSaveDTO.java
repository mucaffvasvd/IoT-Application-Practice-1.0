package com.aquames.module.equipment.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 设备故障上报参数。
 */
@Data
public class FaultSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "故障设备不能为空")
    private Long equipmentId;

    @NotBlank(message = "故障描述不能为空")
    @Size(max = 500, message = "故障描述不能超过 500 个字符")
    private String faultDesc;

    @NotNull(message = "紧急程度不能为空")
    @Min(value = 1, message = "紧急程度只能为一般(1)、重要(2)或紧急(3)")
    @Max(value = 3, message = "紧急程度只能为一般(1)、重要(2)或紧急(3)")
    private Integer severity;

    /** 上报人；为空时取当前登录账号绑定的在职员工 */
    private Long reporterId;

    /** 上报时间，缺省当前时间；支持 yyyy-MM-dd HH:mm[:ss] 或 ISO 本地时间 */
    private String reportTime;

    @Size(max = 500, message = "备注不能超过 500 个字符")
    private String remark;
}
