package com.aquames.module.equipment.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 维修开工参数。
 */
@Data
public class RepairStartDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "派工单不能为空")
    private Long repairId;
}
