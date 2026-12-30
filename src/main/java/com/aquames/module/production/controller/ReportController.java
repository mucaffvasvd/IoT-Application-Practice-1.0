package com.aquames.module.production.controller;

import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.common.Result;
import com.aquames.framework.annotation.OperLog;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.production.dto.ReportQueryDTO;
import com.aquames.module.production.dto.ReportSaveDTO;
import com.aquames.module.production.service.ReportService;
import com.aquames.module.production.vo.ReportVO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.validation.Valid;

/**
 * 生产管理控制器五：生产报工（/production/report）。
 */
@Controller
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/production/report")
    @RequiresPerm("prod:report:list")
    public String page(Model model) {
        model.addAttribute("pageTitle", "生产报工");
        return "production/report/list";
    }

    @GetMapping("/api/production/report/page")
    @RequiresPerm("prod:report:list")
    @ResponseBody
    public Result<PageResult<ReportVO>> pageData(ReportQueryDTO query) {
        return Result.success(reportService.page(query));
    }

    @GetMapping("/api/production/report/{reportId}")
    @RequiresPerm("prod:report:list")
    @ResponseBody
    public Result<ReportVO> detail(@PathVariable("reportId") Long reportId) {
        return Result.success(reportService.getById(reportId));
    }

    @PostMapping("/api/production/report/add")
    @RequiresPerm("prod:report:add")
    @OperLog(title = "生产报工", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<Void> add(@Valid @RequestBody ReportSaveDTO dto) {
        reportService.reportWork(dto);
        return Result.success();
    }

    @PostMapping("/api/production/report/delete")
    @RequiresPerm("prod:report:delete")
    @OperLog(title = "生产报工-删除", businessType = Constants.LOG_BIZ_DELETE)
    @ResponseBody
    public Result<Void> delete(@RequestParam("reportId") Long reportId) {
        reportService.delete(reportId);
        return Result.success();
    }
}
