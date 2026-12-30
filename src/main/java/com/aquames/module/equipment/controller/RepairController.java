package com.aquames.module.equipment.controller;

import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.common.Result;
import com.aquames.framework.annotation.OperLog;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.equipment.dto.RepairCloseDTO;
import com.aquames.module.equipment.dto.RepairDispatchDTO;
import com.aquames.module.equipment.dto.RepairFinishDTO;
import com.aquames.module.equipment.dto.RepairQueryDTO;
import com.aquames.module.equipment.dto.RepairStartDTO;
import com.aquames.module.equipment.service.MaintenanceService;
import com.aquames.module.equipment.vo.RepairOrderVO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.validation.Valid;

/**
 * 设备维修派工控制器：页面 /equipment/repair，接口 /api/equipment/repair/*。
 * <p>关闭归档复用 eqm:repair:finish 权限（菜单未单独设置 eqm:repair:close 按钮权限）。</p>
 */
@Controller
public class RepairController {

    private final MaintenanceService maintenanceService;

    public RepairController(MaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
    }

    @GetMapping("/equipment/repair")
    @RequiresPerm("eqm:repair:list")
    public String page(Model model) {
        model.addAttribute("pageTitle", "维修派工");
        return "equipment/repair/list";
    }

    @GetMapping("/api/equipment/repair/page")
    @RequiresPerm("eqm:repair:list")
    @ResponseBody
    public Result<PageResult<RepairOrderVO>> pageData(RepairQueryDTO query) {
        return Result.success(maintenanceService.pageRepairs(query));
    }

    @GetMapping("/api/equipment/repair/{repairId}")
    @RequiresPerm("eqm:repair:list")
    @ResponseBody
    public Result<RepairOrderVO> detail(@PathVariable("repairId") Long repairId) {
        return Result.success(maintenanceService.getRepair(repairId));
    }

    @PostMapping("/api/equipment/repair/dispatch")
    @RequiresPerm("eqm:repair:dispatch")
    @OperLog(title = "设备维修派工", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> dispatch(@Valid @RequestBody RepairDispatchDTO dto) {
        maintenanceService.dispatch(dto.getFaultId(), dto.getRepairerId(), dto.getReassignReason());
        return Result.success();
    }

    @PostMapping("/api/equipment/repair/start")
    @RequiresPerm("eqm:repair:start")
    @OperLog(title = "设备维修开工", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> start(@Valid @RequestBody RepairStartDTO dto) {
        maintenanceService.startRepair(dto.getRepairId());
        return Result.success();
    }

    @PostMapping("/api/equipment/repair/finish")
    @RequiresPerm("eqm:repair:finish")
    @OperLog(title = "设备维修完工", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> finish(@Valid @RequestBody RepairFinishDTO dto) {
        maintenanceService.finishRepair(dto);
        return Result.success();
    }

    @PostMapping("/api/equipment/repair/close")
    @RequiresPerm("eqm:repair:finish")
    @OperLog(title = "设备故障关闭", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> close(@Valid @RequestBody RepairCloseDTO dto) {
        maintenanceService.closeFault(dto.getFaultId());
        return Result.success();
    }
}
