package com.aquames.module.alert.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 规则预警条目（实时计算 + 当前用户已读/忽略状态）。
 */
@Data
public class AlertVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 稳定的业务键，例如 STOCK_LOW:3、WO_OVERDUE:2 */
    private String key;
    /** 分类：STOCK / WORK_ORDER / QUALITY / EQUIPMENT / SECURITY */
    private String type;
    private String typeLabel;
    /** 级别：HIGH / MEDIUM / LOW */
    private String level;
    private String levelLabel;
    /** 当前用户视角的状态：NEW / ACK / IGNORED */
    private String status;
    private String title;
    private String content;
    private String suggestion;
    private String actionUrl;
    private String actionLabel;
    /** 业务时间提示，例如“计划结束 2026-12-31 18:00”或“实时检测” */
    private String timeText;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime occurredAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime ignoreUntil;
}
