package com.aquames.module.process.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 工序工站实体，对应表 prc_process_station（纯关系表，无公共审计字段）。
 */
@Data
public class PrcProcessStation implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long processId;
    private Long stationId;
    private Long equipmentId;
    /** 0 人工录入 / 1 刷卡 / 2 称重 / 3 计数 */
    private Integer collectMode;
    /** 0 停用 / 1 启用 */
    private Integer status;
}