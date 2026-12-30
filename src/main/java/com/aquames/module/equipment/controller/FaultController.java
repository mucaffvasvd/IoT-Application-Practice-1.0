package com.aquames.module.equipment.controller;

import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.common.Result;
import com.aquames.framework.annotation.OperLog;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.equipment.dto.FaultQueryDTO;
import com.aquames.module.equipment.dto.FaultSaveDTO;
import com.aquames.module.equipment.service.MaintenanceService;
import com.aquames.module.equipment.vo.FaultVO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.validation.Valid;

/**
 * 设备故障上报控制器：页面 /equipment/fault，接口 /api/equipment/fault/*。
 */
@Controller
public class FaultController {

    private final MaintenanceService maintenanceService;

    public FaultController(MaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
    }

    @GetMapping("/equipment/fault")
    @RequiresPerm("eqm:fault:list")
    public String page(Model model) {
        model.addAttribute("pageTitle", "故障上报");
        return "equipment/fault/list";
    }

    @GetMapping("/api/equipment/fault/page")
    @RequiresPerm("eqm:fault:list")
    @ResponseBody
    public Result<PageResult<FaultVO>> pageData(FaultQueryDTO query) {
        return Result.success(maintenanceService.pageFaults(query));
    }

    @GetMapping("/api/equipment/fault/{faultId}")
    @RequiresPerm("eqm:fault:list")
    @ResponseBody
    public Result<FaultVO> detail(@PathVariable("faultId") Long faultId) {
        return Result.success(maintenanceService.getFault(faultId));
    }

    @PostMapping("/api/equipment/fault/add")
    @RequiresPerm("eqm:fault:add")
    @OperLog(title = "设备故障上报", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<Void> add(@Valid @RequestBody FaultSaveDTO dto) {
        maintenanceService.reportFault(dto);
        return Result.success();
    }
}
