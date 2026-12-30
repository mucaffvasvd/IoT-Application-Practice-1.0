package com.aquames.module.statistics.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 人员绩效查询结果：汇总卡片 + 员工行列表。
 */
@Data
public class PerformanceResultVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private PerformanceSummaryVO summary = new PerformanceSummaryVO();
    private List<PerformanceVO> list = new ArrayList<>();
}
