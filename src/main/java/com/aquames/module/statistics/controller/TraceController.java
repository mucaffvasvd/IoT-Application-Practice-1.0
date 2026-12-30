package com.aquames.module.statistics.controller;

import com.aquames.common.Result;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.statistics.service.StatisticsService;
import com.aquames.module.statistics.vo.BatchTraceVO;
import com.aquames.module.statistics.vo.WorkOrderTraceVO;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 质量追溯控制器（菜单 9500）：按工单追溯与按批次追溯。
 */
@Controller
public class TraceController {

    private final StatisticsService statisticsService;

    public TraceController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("/statistics/trace")
    @RequiresPerm("stat:trace:query")
    public String page() {
        return "statistics/trace/list";
    }

    @GetMapping("/api/statistics/trace")
    @ResponseBody
    @RequiresPerm("stat:trace:query")
    public Result<WorkOrderTraceVO> traceWorkOrder(@RequestParam(value = "woNo", required = false) String woNo) {
        return Result.success(statisticsService.traceWorkOrder(woNo));
    }

    @GetMapping("/api/statistics/trace/batch")
    @ResponseBody
    @RequiresPerm("stat:trace:query")
    public Result<BatchTraceVO> traceBatch(@RequestParam(value = "batchNo", required = false) String batchNo) {
        return Result.success(statisticsService.traceBatch(batchNo));
    }
}
