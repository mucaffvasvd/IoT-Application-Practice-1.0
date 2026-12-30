package com.aquames.module.quality.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 残次品处理参数。
 */
@Data
public class DefectHandleDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "残次品记录不能为空")
    private Long defectId;

    @NotNull(message = "处理状态不能为空")
    @Min(value = 1, message = "处理状态只能为已处理(1)或已报废(2)")
    @Max(value = 2, message = "处理状态只能为已处理(1)或已报废(2)")
    private Integer handleStatus;

    @Size(max = 100, message = "处理方式不能超过 100 个字符")
    private String handleMethod;

    @Size(max = 500, message = "备注不能超过 500 个字符")
    private String remark;
}
