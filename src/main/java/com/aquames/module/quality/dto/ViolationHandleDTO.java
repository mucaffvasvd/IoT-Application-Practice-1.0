package com.aquames.module.quality.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 违规记录处理参数。
 */
@Data
public class ViolationHandleDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "违规记录不能为空")
    private Long violationId;

    @NotBlank(message = "处理结果不能为空")
    @Size(max = 200, message = "处理结果不能超过 200 个字符")
    private String handleResult;
}
