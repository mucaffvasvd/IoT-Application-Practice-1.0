package com.aquames.module.system.entity;

import com.aquames.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 操作日志实体，对应表 sys_oper_log。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysOperLog extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long operId;
    private String title;
    /** 0 其它 / 1 新增 / 2 修改 / 3 删除 / 4 授权 / 5 出库 */
    private Integer businessType;
    private String method;
    private String requestMethod;
    private String operName;
    private String deptName;
    private String operUrl;
    private String operIp;
    private String operParam;
    private String jsonResult;
    /** 0 成功 / 1 失败 */
    private Integer status;
    private String errorMsg;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime operTime;
    private Long costTime;
}
