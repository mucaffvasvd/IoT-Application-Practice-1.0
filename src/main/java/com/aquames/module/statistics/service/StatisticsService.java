package com.aquames.module.statistics.service;

import com.aquames.common.PageResult;
import com.aquames.module.statistics.dto.DefectSummaryQueryDTO;
import com.aquames.module.statistics.dto.OrderSummaryQueryDTO;
import com.aquames.module.statistics.dto.PerformanceQueryDTO;
import com.aquames.module.statistics.dto.StockQueryDTO;
import com.aquames.module.statistics.dto.WoProgressQueryDTO;
import com.aquames.module.statistics.dto.YieldQueryDTO;
import com.aquames.module.statistics.vo.BatchTraceVO;
import com.aquames.module.statistics.vo.DefectStatsVO;
import com.aquames.module.statistics.vo.DefectSummaryVO;
import com.aquames.module.statistics.vo.MaterialStockVO;
import com.aquames.module.statistics.vo.OrderStatsVO;
import com.aquames.module.statistics.vo.OrderSummaryVO;
import com.aquames.module.statistics.vo.PerformanceResultVO;
import com.aquames.module.statistics.vo.StockSummaryVO;
import com.aquames.module.statistics.vo.WoProgressSummaryVO;
import com.aquames.module.statistics.vo.WoProgressVO;
import com.aquames.module.statistics.vo.WorkOrderTraceVO;
import com.aquames.module.statistics.vo.YieldVO;

import java.util.List;

/**
 * 统计与追溯服务：成品率、工单进度、物料库存、订单汇总、残次品汇总、人员绩效、工单/批次追溯。
 * 所有方法只读，不写入业务数据。
 */
public interface StatisticsService {

    List<YieldVO> queryYield(YieldQueryDTO query);

    PageResult<WoProgressVO> pageWoProgress(WoProgressQueryDTO query);

    WoProgressSummaryVO summaryWoProgress(WoProgressQueryDTO query);

    PageResult<MaterialStockVO> pageMaterialStock(StockQueryDTO query);

    StockSummaryVO summaryMaterialStock(StockQueryDTO query);

    PageResult<OrderSummaryVO> pageOrderSummary(OrderSummaryQueryDTO query);

    OrderStatsVO summaryOrderSummary(OrderSummaryQueryDTO query);

    PageResult<DefectSummaryVO> pageDefectSummary(DefectSummaryQueryDTO query);

    DefectStatsVO summaryDefectSummary(DefectSummaryQueryDTO query);

    PerformanceResultVO queryPerformance(PerformanceQueryDTO query);

    WorkOrderTraceVO traceWorkOrder(String woNo);

    BatchTraceVO traceBatch(String batchNo);
}
