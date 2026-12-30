package com.aquames.module.statistics.controller;

import com.aquames.common.PageResult;
import com.aquames.common.Result;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.statistics.dto.DefectSummaryQueryDTO;
import com.aquames.module.statistics.dto.OrderSummaryQueryDTO;
import com.aquames.module.statistics.dto.PerformanceQueryDTO;
import com.aquames.module.statistics.dto.StockQueryDTO;
import com.aquames.module.statistics.dto.WoProgressQueryDTO;
import com.aquames.module.statistics.service.StatisticsService;
import com.aquames.module.statistics.vo.DefectStatsVO;
import com.aquames.module.statistics.vo.DefectSummaryVO;
import com.aquames.module.statistics.vo.MaterialStockVO;
import com.aquames.module.statistics.vo.OrderStatsVO;
import com.aquames.module.statistics.vo.OrderSummaryVO;
import com.aquames.module.statistics.vo.PerformanceResultVO;
import com.aquames.module.statistics.vo.StockSummaryVO;
import com.aquames.module.statistics.vo.WoProgressSummaryVO;
import com.aquames.module.statistics.vo.WoProgressVO;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 统计分析控制器（菜单 9000）：工单进度、物料库存、订单工单汇总、残次品汇总、人员绩效。
 */
@Controller
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    /* ---------------- 9100 工单进度 ---------------- */

    @GetMapping("/statistics/wo-progress")
    @RequiresPerm("stat:progress:list")
    public String woProgressPage() {
        return "statistics/woProgress/list";
    }

    @GetMapping("/api/statistics/wo-progress/page")
    @ResponseBody
    @RequiresPerm("stat:progress:list")
    public Result<PageResult<WoProgressVO>> woProgressPageData(WoProgressQueryDTO query) {
        return Result.success(statisticsService.pageWoProgress(query));
    }

    @GetMapping("/api/statistics/wo-progress/summary")
    @ResponseBody
    @RequiresPerm("stat:progress:list")
    public Result<WoProgressSummaryVO> woProgressSummary(WoProgressQueryDTO query) {
        return Result.success(statisticsService.summaryWoProgress(query));
    }

    /* ---------------- 9200 物料库存 ---------------- */

    @GetMapping("/statistics/stock")
    @RequiresPerm("stat:stock:list")
    public String stockPage() {
        return "statistics/stock/list";
    }

    @GetMapping("/api/statistics/stock/page")
    @ResponseBody
    @RequiresPerm("stat:stock:list")
    public Result<PageResult<MaterialStockVO>> stockPageData(StockQueryDTO query) {
        return Result.success(statisticsService.pageMaterialStock(query));
    }

    @GetMapping("/api/statistics/stock/summary")
    @ResponseBody
    @RequiresPerm("stat:stock:list")
    public Result<StockSummaryVO> stockSummary(StockQueryDTO query) {
        return Result.success(statisticsService.summaryMaterialStock(query));
    }

    /* ---------------- 9300 订单工单汇总 ---------------- */

    @GetMapping("/statistics/order-summary")
    @RequiresPerm("stat:order:list")
    public String orderSummaryPage() {
        return "statistics/orderSummary/list";
    }

    @GetMapping("/api/statistics/order-summary/page")
    @ResponseBody
    @RequiresPerm("stat:order:list")
    public Result<PageResult<OrderSummaryVO>> orderSummaryPageData(OrderSummaryQueryDTO query) {
        return Result.success(statisticsService.pageOrderSummary(query));
    }

    @GetMapping("/api/statistics/order-summary/summary")
    @ResponseBody
    @RequiresPerm("stat:order:list")
    public Result<OrderStatsVO> orderSummaryStats(OrderSummaryQueryDTO query) {
        return Result.success(statisticsService.summaryOrderSummary(query));
    }

    /* ---------------- 9400 残次品汇总 ---------------- */

    @GetMapping("/statistics/defect")
    @RequiresPerm("stat:defect:list")
    public String defectPage() {
        return "statistics/defect/list";
    }

    @GetMapping("/api/statistics/defect/page")
    @ResponseBody
    @RequiresPerm("stat:defect:list")
    public Result<PageResult<DefectSummaryVO>> defectPageData(DefectSummaryQueryDTO query) {
        return Result.success(statisticsService.pageDefectSummary(query));
    }

    @GetMapping("/api/statistics/defect/summary")
    @ResponseBody
    @RequiresPerm("stat:defect:list")
    public Result<DefectStatsVO> defectSummary(DefectSummaryQueryDTO query) {
        return Result.success(statisticsService.summaryDefectSummary(query));
    }

    /* ---------------- 9600 人员绩效 ---------------- */

    @GetMapping("/statistics/performance")
    @RequiresPerm("stat:performance:list")
    public String performancePage() {
        return "statistics/performance/list";
    }

    @GetMapping("/api/statistics/performance")
    @ResponseBody
    @RequiresPerm("stat:performance:list")
    public Result<PerformanceResultVO> performanceData(PerformanceQueryDTO query) {
        return Result.success(statisticsService.queryPerformance(query));
    }
}
