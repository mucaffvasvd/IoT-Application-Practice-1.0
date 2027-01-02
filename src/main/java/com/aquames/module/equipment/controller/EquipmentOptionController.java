package com.aquames.module.equipment.controller;

import com.aquames.common.OptionSanitizer;
import com.aquames.common.Result;
import com.aquames.framework.annotation.RequiresAnyPerm;
import com.aquames.module.base.entity.BasEmployee;
import com.aquames.module.equipment.service.MaintenanceService;
import com.aquames.module.equipment.vo.FaultVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 设备管理下拉选项接口：
 * 当前登录人绑定的员工信息仅返回裁剪后的基础字段；维修人、待派工故障按设备维修业务权限放行。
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
        BasEmployee employee = maintenanceService.currentEmployee();
        OptionSanitizer.employee(employee);
        return Result.success(employee);
    }

    @GetMapping("/repairers")
    @RequiresAnyPerm({"eqm:repair:list", "eqm:repair:dispatch"})
    @ResponseBody
    public Result<List<BasEmployee>> repairers() {
        List<BasEmployee> list = maintenanceService.repairerOptions();
        for (BasEmployee employee : list) {
            OptionSanitizer.employee(employee);
        }
        return Result.success(list);
    }

    @GetMapping("/pendingFaults")
    @RequiresAnyPerm({"eqm:repair:list", "eqm:repair:dispatch", "eqm:repair:start", "eqm:repair:finish"})
    @ResponseBody
    public Result<List<FaultVO>> pendingFaults() {
        return Result.success(maintenanceService.pendingFaults());
    }
}
