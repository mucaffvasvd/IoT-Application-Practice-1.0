package com.aquames.module.process.controller;

import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.common.Result;
import com.aquames.framework.annotation.OperLog;
import com.aquames.framework.annotation.RequiresAnyPerm;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.process.dto.ProcessQueryDTO;
import com.aquames.module.process.dto.ProcessSaveDTO;
import com.aquames.module.process.dto.ProcessStationQueryDTO;
import com.aquames.module.process.dto.ProcessStationSaveDTO;
import com.aquames.module.process.entity.PrcProcess;
import com.aquames.module.process.service.ProcessService;
import com.aquames.module.process.vo.ProcessStationVO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.validation.Valid;
import java.util.List;

/**
 * 工艺管理控制器一：工序管理（/process/process）与工序工站（/process/process-station）。
 */
@Controller
public class ProcessController {

    private final ProcessService processService;

    public ProcessController(ProcessService processService) {
        this.processService = processService;
    }

    /* ---------------- 工序管理 ---------------- */

    @GetMapping("/process/process")
    @RequiresPerm("prc:process:list")
    public String processPage(Model model) {
        model.addAttribute("pageTitle", "工序管理");
        return "process/process/list";
    }

    @GetMapping("/api/process/process/page")
    @RequiresPerm("prc:process:list")
    @ResponseBody
    public Result<PageResult<PrcProcess>> processPageData(ProcessQueryDTO query) {
        return Result.success(processService.page(query));
    }

    @GetMapping("/api/process/process/options")
    @RequiresAnyPerm({"prc:process:list", "prc:process:add", "prc:process:edit",
            "prc:processStation:list", "prc:processStation:add", "prc:processStation:edit",
            "prc:routeProcess:list", "prc:routeProcess:add", "prc:routeProcess:edit",
            "prc:route:list", "prc:route:add", "prc:route:edit"})
    @ResponseBody
    public Result<List<PrcProcess>> processOptions(@RequestParam(value = "status", required = false) Integer status) {
        return Result.success(processService.options(status));
    }

    @GetMapping("/api/process/process/{processId}")
    @RequiresPerm("prc:process:list")
    @ResponseBody
    public Result<PrcProcess> processDetail(@PathVariable("processId") Long processId) {
        return Result.success(processService.getById(processId));
    }

    @PostMapping("/api/process/process/add")
    @RequiresPerm("prc:process:add")
    @OperLog(title = "工序管理", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<Void> processAdd(@Valid @RequestBody ProcessSaveDTO dto) {
        processService.add(dto);
        return Result.success();
    }

    @PostMapping("/api/process/process/edit")
    @RequiresPerm("prc:process:edit")
    @OperLog(title = "工序管理", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> processEdit(@Valid @RequestBody ProcessSaveDTO dto) {
        processService.update(dto);
        return Result.success();
    }

    @PostMapping("/api/process/process/delete")
    @RequiresPerm("prc:process:delete")
    @OperLog(title = "工序管理", businessType = Constants.LOG_BIZ_DELETE)
    @ResponseBody
    public Result<Void> processDelete(@RequestParam("processId") Long processId) {
        processService.delete(processId);
        return Result.success();
    }

    /* ---------------- 工序工站 ---------------- */

    @GetMapping("/process/process-station")
    @RequiresPerm("prc:processStation:list")
    public String processStationPage(Model model) {
        model.addAttribute("pageTitle", "工序工站");
        return "process/processStation/list";
    }

    @GetMapping("/api/process/processStation/page")
    @RequiresPerm("prc:processStation:list")
    @ResponseBody
    public Result<PageResult<ProcessStationVO>> processStationPageData(ProcessStationQueryDTO query) {
        return Result.success(processService.pageStation(query));
    }

    @PostMapping("/api/process/processStation/add")
    @RequiresPerm("prc:processStation:add")
    @OperLog(title = "工序工站", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<Void> processStationAdd(@Valid @RequestBody ProcessStationSaveDTO dto) {
        processService.addStation(dto);
        return Result.success();
    }

    @PostMapping("/api/process/processStation/edit")
    @RequiresPerm("prc:processStation:edit")
    @OperLog(title = "工序工站", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> processStationEdit(@Valid @RequestBody ProcessStationSaveDTO dto) {
        processService.updateStation(dto);
        return Result.success();
    }

    @PostMapping("/api/process/processStation/delete")
    @RequiresPerm("prc:processStation:delete")
    @OperLog(title = "工序工站", businessType = Constants.LOG_BIZ_DELETE)
    @ResponseBody
    public Result<Void> processStationDelete(@RequestParam("processId") Long processId,
                                             @RequestParam("stationId") Long stationId) {
        processService.deleteStation(processId, stationId);
        return Result.success();
    }
}