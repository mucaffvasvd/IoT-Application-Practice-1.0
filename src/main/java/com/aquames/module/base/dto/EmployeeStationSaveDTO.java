package com.aquames.module.base.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.io.Serializable;

/**
 * 员工工位绑定新增/修改参数。
 */
@Data
public class EmployeeStationSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "员工不能为空")
    private Long empId;

    @NotNull(message = "工位不能为空")
    private Long stationId;

    @Pattern(regexp = "^[01]$", message = "是否主岗只能为 1（主岗）或 0（兼岗）")
    private String isPrimary;
}