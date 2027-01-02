package com.aquames.module.alert.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 预警统计（按当前用户可见范围计算）。
 */
@Data
public class AlertSummaryVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 未解除预警数（未读 + 已读，不含已忽略） */
    private int total;
    private int unread;
    private int acknowledged;
    private int ignored;
    /** 未解除预警中级别为 HIGH 的数量 */
    private int high;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime generatedAt;
}
