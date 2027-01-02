package com.aquames.module.alert.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 预警确认/忽略/恢复操作参数。
 */
@Data
public class AlertActionDTO {

    @NotBlank(message = "预警标识不能为空")
    @Size(max = 160, message = "预警标识长度不能超过 160 个字符")
    private String key;
}
