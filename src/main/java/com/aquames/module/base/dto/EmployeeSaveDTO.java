package com.aquames.module.base.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * 员工新增/修改参数。
 */
@Data
public class EmployeeSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long empId;

    @NotBlank(message = "工号不能为空")
    @Pattern(regexp = "^[A-Za-z0-9_-]{2,20}$", message = "工号须为 2-20 位字母、数字、下划线或短横线")
    private String empNo;

    @NotBlank(message = "员工姓名不能为空")
    @Size(max = 50, message = "员工姓名不能超过 50 个字符")
    private String empName;

    @Min(value = 0, message = "性别非法")
    @Max(value = 2, message = "性别非法")
    private Integer gender;

    @Size(max = 64, message = "一卡通卡号不能超过 64 个字符")
    private String cardNo;

    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Size(max = 50, message = "岗位不能超过 50 个字符")
    private String post;

    @NotNull(message = "所属组织不能为空")
    private Long orgId;

    /** 默认工位ID，可为空 */
    private Long stationId;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate hireDate;

    @Min(value = 0, message = "在职状态非法")
    @Max(value = 1, message = "在职状态非法")
    private Integer status;
}