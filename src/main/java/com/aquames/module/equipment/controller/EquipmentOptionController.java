package com.aquames.module.equipment.controller;

import com.aquames.common.Result;
import com.aquames.module.base.entity.BasEmployee;
import com.aquames.module.equipment.service.MaintenanceService;
import com.aquames.module.equipment.vo.FaultVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 设备管理下拉选项接口（登录即可访问）。
 */
@RestController
@RequestMapping("/api/equipment/options")
public class EquipmentOptionController {

    private final MaintenanceService maintenanceService;

    public EquipmentOptionController(MaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
    }

    @GetMapping("/currentEmployee")
    @ResponseBody
    public Result<BasEmployee> currentEmployee() {
        return Result.success(maintenanceService.currentEmployee());
    }

    @GetMapping("/repairers")
    @ResponseBody
    public Result<List<BasEmployee>> repairers() {
        return Result.success(maintenanceService.repairerOptions());
    }

    @GetMapping("/pendingFaults")
    @ResponseBody
    public Result<List<FaultVO>> pendingFaults() {
        return Result.success(maintenanceService.pendingFaults());
    }
}
