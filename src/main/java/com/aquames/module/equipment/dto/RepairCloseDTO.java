package com.aquames.module.equipment.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 故障单关闭归档参数。
 */
@Data
public class RepairCloseDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "故障单不能为空")
    private Long faultId;
}
