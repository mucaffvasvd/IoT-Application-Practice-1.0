package com.aquames.module.quality.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 异常工序处理参数。
 */
@Data
public class AbnormalHandleDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "异常工序记录不能为空")
    private Long abnormalId;

    @NotNull(message = "处理状态不能为空")
    @Min(value = 1, message = "处理状态只能为处理中(1)或已关闭(2)")
    @Max(value = 2, message = "处理状态只能为处理中(1)或已关闭(2)")
    private Integer handleStatus;

    /** 处理人；为空时优先保留原处理人，否则取当前登录账号绑定的在职员工 */
    private Long handlerId;

    @Size(max = 500, message = "处理结果不能超过 500 个字符")
    private String handleResult;
}
