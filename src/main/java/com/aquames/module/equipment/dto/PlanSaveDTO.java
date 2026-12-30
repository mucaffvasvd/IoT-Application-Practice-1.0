package com.aquames.module.equipment.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * 设备保养计划新增/修改参数。
 */
@Data
public class PlanSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 为空表示新增，非空表示修改 */
    private Long planId;

    @NotNull(message = "设备不能为空")
    private Long equipmentId;

    @NotBlank(message = "计划名称不能为空")
    @Size(max = 100, message = "计划名称不能超过 100 个字符")
    private String planName;

    @Size(max = 500, message = "保养内容不能超过 500 个字符")
    private String content;

    @NotNull(message = "保养周期不能为空")
    @Min(value = 1, message = "保养周期必须大于 0 天")
    @Max(value = 3650, message = "保养周期不能超过 3650 天")
    private Integer cycleDays;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate lastDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate nextDate;

    private Long ownerId;

    /** 仅可设置 0 停用 / 1 启用；2 已到期由系统按下次保养日期自动判定 */
    @Min(value = 0, message = "计划状态只能为停用(0)或启用(1)")
    @Max(value = 1, message = "计划状态只能为停用(0)或启用(1)")
    private Integer status;

    @Size(max = 500, message = "备注不能超过 500 个字符")
    private String remark;
}
