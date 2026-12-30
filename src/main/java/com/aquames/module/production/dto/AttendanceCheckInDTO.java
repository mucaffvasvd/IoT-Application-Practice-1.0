package com.aquames.module.production.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 上岗登记参数：卡号与员工至少填写一项。
 */
@Data
public class AttendanceCheckInDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long empId;

    @Size(max = 64, message = "卡号不能超过 64 个字符")
    private String cardNo;

    @NotNull(message = "上岗工位不能为空")
    private Long stationId;

    private Long woId;

    @Min(value = 1, message = "上岗来源非法")
    @Max(value = 3, message = "上岗来源非法")
    private Integer source;

    @Size(max = 500, message = "备注不能超过 500 个字符")
    private String remark;
}
