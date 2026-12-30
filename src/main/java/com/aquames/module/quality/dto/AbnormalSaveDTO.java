package com.aquames.module.quality.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 异常工序登记参数。
 */
@Data
public class AbnormalSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "工单不能为空")
    private Long woId;

    @NotNull(message = "工序不能为空")
    private Long processId;

    @NotBlank(message = "异常类型不能为空")
    @Size(max = 50, message = "异常类型不能超过 50 个字符")
    private String abnormalType;

    @Size(max = 500, message = "异常描述不能超过 500 个字符")
    private String abnormalDesc;

    /** 发现时间，缺省当前时间；支持 yyyy-MM-dd HH:mm[:ss] 或 ISO 本地时间 */
    private String findTime;

    /** 发现人；为空时取当前登录账号绑定的在职员工 */
    private Long finderId;
}
