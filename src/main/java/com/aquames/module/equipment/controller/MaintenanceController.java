package com.aquames.module.equipment.controller;

import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.common.Result;
import com.aquames.framework.annotation.OperLog;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.equipment.dto.PlanExecuteDTO;
import com.aquames.module.equipment.dto.PlanQueryDTO;
import com.aquames.module.equipment.dto.PlanSaveDTO;
import com.aquames.module.equipment.dto.RecordQueryDTO;
import com.aquames.module.equipment.service.MaintenanceService;
import com.aquames.module.equipment.vo.MaintenancePlanVO;
import com.aquames.module.equipment.vo.MaintenanceRecordVO;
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
 * 设备保养控制器：保养计划页面 /equipment/plan，保养记录页面 /equipment/record。
 */
@Controller
public class MaintenanceController {

    private final MaintenanceService maintenanceService;

    public MaintenanceController(MaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
    }

    @GetMapping("/equipment/plan")
    @RequiresPerm("eqm:plan:list")
    public String planPage(Model model) {
        model.addAttribute("pageTitle", "保养计划");
        return "equipment/plan/list";
    }

    @GetMapping("/api/equipment/plan/page")
    @RequiresPerm("eqm:plan:list")
    @ResponseBody
    public Result<PageResult<MaintenancePlanVO>> planPageData(PlanQueryDTO query) {
        return Result.success(maintenanceService.pagePlans(query));
    }

    @GetMapping("/api/equipment/plan/{planId}")
    @RequiresPerm("eqm:plan:list")
    @ResponseBody
    public Result<MaintenancePlanVO> planDetail(@PathVariable("planId") Long planId) {
        return Result.success(maintenanceService.getPlan(planId));
    }

    @PostMapping("/api/equipment/plan/add")
    @RequiresPerm("eqm:plan:add")
    @OperLog(title = "设备保养计划", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<Void> addPlan(@Valid @RequestBody PlanSaveDTO dto) {
        dto.setPlanId(null);
        maintenanceService.savePlan(dto);
        return Result.success();
    }

    @PostMapping("/api/equipment/plan/edit")
    @RequiresPerm("eqm:plan:edit")
    @OperLog(title = "设备保养计划", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> editPlan(@Valid @RequestBody PlanSaveDTO dto) {
        if (dto.getPlanId() == null) {
            return Result.fail(400, "保养计划ID不能为空");
        }
        maintenanceService.savePlan(dto);
        return Result.success();
    }

    @PostMapping("/api/equipment/plan/delete")
    @RequiresPerm("eqm:plan:delete")
    @OperLog(title = "设备保养计划", businessType = Constants.LOG_BIZ_DELETE)
    @ResponseBody
    public Result<Void> deletePlan(@RequestParam("planId") Long planId) {
        maintenanceService.deletePlan(planId);
        return Result.success();
    }

    @PostMapping("/api/equipment/plan/execute")
    @RequiresPerm("eqm:plan:execute")
    @OperLog(title = "设备保养执行", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> executePlan(@Valid @RequestBody PlanExecuteDTO dto) {
        maintenanceService.executePlan(dto);
        return Result.success();
    }

    @GetMapping("/equipment/record")
    @RequiresPerm("eqm:record:list")
    public String recordPage(Model model) {
        model.addAttribute("pageTitle", "保养记录");
        return "equipment/record/list";
    }

    @GetMapping("/api/equipment/record/page")
    @RequiresPerm("eqm:record:list")
    @ResponseBody
    public Result<PageResult<MaintenanceRecordVO>> recordPageData(RecordQueryDTO query) {
        return Result.success(maintenanceService.pageRecords(query));
    }
}
