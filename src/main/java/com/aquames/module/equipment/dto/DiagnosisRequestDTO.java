package com.aquames.module.equipment.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 故障诊断请求参数。
 */
@Data
public class DiagnosisRequestDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "请选择故障设备")
    private Long equipmentId;

    @NotBlank(message = "请填写故障现象描述")
    @Size(max = 500, message = "故障描述不能超过 500 个字符")
    private String faultDesc;

    @Min(value = 1, message = "紧急程度非法")
    @Max(value = 3, message = "紧急程度非法")
    private Integer severity;
}
