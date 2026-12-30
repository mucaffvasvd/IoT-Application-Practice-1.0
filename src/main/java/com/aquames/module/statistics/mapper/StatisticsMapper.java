package com.aquames.module.statistics.mapper;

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
import com.aquames.module.statistics.vo.PerformanceVO;
import com.aquames.module.statistics.vo.StockSummaryVO;
import com.aquames.module.statistics.vo.WoProgressSummaryVO;
import com.aquames.module.statistics.vo.WoProgressVO;
import com.aquames.module.statistics.vo.WorkOrderTraceVO;
import com.aquames.module.statistics.vo.YieldVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 统计与追溯 Mapper：统计汇总统一读取 5 个数据库视图；追溯与绩效按只读查询访问业务表。
 */
@Mapper
public interface StatisticsMapper {

    /* ---------------- 切片成品率（v_emp_yield） ---------------- */

    List<YieldVO> selectYieldList(YieldQueryDTO query);

    /* ---------------- 工单进度（v_wo_progress） ---------------- */

    List<WoProgressVO> selectWoProgressList(WoProgressQueryDTO query);

    WoProgressSummaryVO selectWoProgressSummary(WoProgressQueryDTO query);

    /* ---------------- 物料库存汇总（v_material_stock） ---------------- */

    List<MaterialStockVO> selectMaterialStockList(StockQueryDTO query);

    StockSummaryVO selectMaterialStockSummary(StockQueryDTO query);

    /* ---------------- 订单工单汇总（v_order_wo_summary） ---------------- */

    List<OrderSummaryVO> selectOrderSummaryList(OrderSummaryQueryDTO query);

    OrderStatsVO selectOrderSummaryStats(OrderSummaryQueryDTO query);

    /* ---------------- 残次品汇总（v_defect_summary） ---------------- */

    List<DefectSummaryVO> selectDefectSummaryList(DefectSummaryQueryDTO query);

    DefectStatsVO selectDefectSummaryStats(DefectSummaryQueryDTO query);

    /* ---------------- 人员绩效基础统计 ---------------- */

    List<PerformanceVO> selectPerformanceList(PerformanceQueryDTO query);

    /* ---------------- 工单质量追溯 ---------------- */

    WorkOrderTraceVO selectWorkOrderTrace(@Param("woNo") String woNo);

    List<WorkOrderTraceVO.MaterialTrace> selectTraceMaterials(@Param("woId") Long woId);

    List<WorkOrderTraceVO.TransactionTrace> selectTraceTransactions(@Param("woNo") String woNo);

    List<WorkOrderTraceVO.ProcessTrace> selectTraceProcesses(@Param("woId") Long woId);

    List<WorkOrderTraceVO.ReportTrace> selectTraceReports(@Param("woId") Long woId);

    List<WorkOrderTraceVO.DefectTrace> selectTraceDefects(@Param("woId") Long woId);

    List<WorkOrderTraceVO.AbnormalTrace> selectTraceAbnormals(@Param("woId") Long woId);

    List<WorkOrderTraceVO.ViolationTrace> selectTraceViolations(@Param("woId") Long woId);

    /* ---------------- 批次追溯 ---------------- */

    BatchTraceVO selectBatchTrace(@Param("batchNo") String batchNo);

    List<BatchTraceVO.TransactionItem> selectBatchTransactions(@Param("batchId") Long batchId);

    List<BatchTraceVO.RelatedWorkOrder> selectBatchWorkOrders(@Param("batchId") Long batchId);
}
