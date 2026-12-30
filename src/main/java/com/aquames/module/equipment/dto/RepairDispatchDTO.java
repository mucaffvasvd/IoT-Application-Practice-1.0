package com.aquames.module.equipment.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 故障派工/改派参数。
 */
@Data
public class RepairDispatchDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "故障单不能为空")
    private Long faultId;

    @NotNull(message = "维修人不能为空")
    private Long repairerId;

    /** 改派时必填，记录在原派工单备注中 */
    @Size(max = 300, message = "改派原因不能超过 300 个字符")
    private String reassignReason;
}
