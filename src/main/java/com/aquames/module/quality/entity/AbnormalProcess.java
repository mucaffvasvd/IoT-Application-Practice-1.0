package com.aquames.module.quality.entity;

import com.aquames.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 异常工序记录实体，对应表 qms_abnormal_process。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AbnormalProcess extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long abnormalId;
    private Long woId;
    private Long processId;
    private String abnormalType;
    private String abnormalDesc;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime findTime;

    private Long finderId;
    private Long handlerId;
    /** 0 待处理 / 1 处理中 / 2 已关闭 */
    private Integer handleStatus;
    private String handleResult;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime closeTime;
}
