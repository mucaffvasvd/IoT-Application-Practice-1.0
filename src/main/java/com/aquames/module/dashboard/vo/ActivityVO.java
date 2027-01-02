package com.aquames.module.dashboard.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 工作台最近操作动态（仅具备操作日志查看权限的角色可见）。
 */
@Data
public class ActivityVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long operId;
    private String title;
    private String operName;
    private String operUrl;
    private Integer status;
    private String errorMsg;
    private Long costTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime operTime;
}
