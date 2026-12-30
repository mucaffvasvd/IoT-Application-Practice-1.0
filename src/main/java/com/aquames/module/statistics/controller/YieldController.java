package com.aquames.module.statistics.controller;

import com.aquames.common.Result;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.statistics.dto.YieldQueryDTO;
import com.aquames.module.statistics.service.StatisticsService;
import com.aquames.module.statistics.vo.YieldVO;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 切片成品率统计控制器（菜单 6400 成品率统计，质量管理模块）。
 */
@Controller
public class YieldController {

    private final StatisticsService statisticsService;

    public YieldController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("/quality/yield")
    @RequiresPerm("qms:yield:query")
    public String page() {
        return "quality/yield/list";
    }

    @GetMapping("/api/statistics/yield")
    @ResponseBody
    @RequiresPerm("qms:yield:query")
    public Result<List<YieldVO>> list(YieldQueryDTO query) {
        return Result.success(statisticsService.queryYield(query));
    }
}
