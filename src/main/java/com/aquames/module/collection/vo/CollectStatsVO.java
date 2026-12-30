package com.aquames.module.collection.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 采集记录统计。
 */
@Data
public class CollectStatsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long totalCount;
    private Long normalCount;
    private Long parseFailCount;
    private Long voidCount;
    private Long todayCount;
}
