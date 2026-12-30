package com.aquames.module.equipment.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * 设备台账新增/修改参数。
 */
@Data
public class EquipmentSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long equipmentId;

    @NotBlank(message = "设备编码不能为空")
    @Pattern(regexp = "^[A-Za-z0-9_-]{2,32}$", message = "设备编码须为 2-32 位字母、数字、下划线或短横线")
    private String equipmentCode;

    @NotBlank(message = "设备名称不能为空")
    @Size(max = 100, message = "设备名称不能超过 100 个字符")
    private String equipmentName;

    @NotBlank(message = "设备类型不能为空")
    @Size(max = 50, message = "设备类型不能超过 50 个字符")
    private String equipmentType;

    @Size(max = 100, message = "规格型号不能超过 100 个字符")
    private String spec;

    /** 安装位置ID（工位） */
    private Long orgId;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate purchaseDate;

    @Min(value = 0, message = "设备状态非法")
    @Max(value = 4, message = "设备状态非法")
    private Integer status;

    @Size(max = 500, message = "备注不能超过 500 个字符")
    private String remark;
}