package com.aquames.module.quality.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 违规记录登记参数。
 */
@Data
public class ViolationSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "工单不能为空")
    private Long woId;

    @NotNull(message = "工站不能为空")
    private Long stationId;

    @NotNull(message = "违规员工不能为空")
    private Long empId;

    @NotBlank(message = "违规类型不能为空")
    @Size(max = 50, message = "违规类型不能超过 50 个字符")
    private String violationType;

    @Size(max = 500, message = "违规说明不能超过 500 个字符")
    private String violationDesc;

    /** 违规时间，缺省当前时间；支持 yyyy-MM-dd HH:mm[:ss] 或 ISO 本地时间 */
    private String violationTime;

    /** 记录人；为空时取当前登录账号绑定的在职员工 */
    private Long recorderId;
}
