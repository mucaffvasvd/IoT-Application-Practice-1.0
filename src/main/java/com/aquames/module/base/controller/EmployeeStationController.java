package com.aquames.module.base.controller;

import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.common.Result;
import com.aquames.framework.annotation.OperLog;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.base.dto.EmployeeStationQueryDTO;
import com.aquames.module.base.dto.EmployeeStationSaveDTO;
import com.aquames.module.base.service.EmployeeStationService;
import com.aquames.module.base.vo.EmployeeStationVO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.validation.Valid;

/**
 * 员工工位控制器：页面 /base/employee-station，接口 /api/base/employee-station/*。
 */
@Controller
public class EmployeeStationController {

    private final EmployeeStationService employeeStationService;

    public EmployeeStationController(EmployeeStationService employeeStationService) {
        this.employeeStationService = employeeStationService;
    }

    @GetMapping("/base/employee-station")
    @RequiresPerm("base:station:list")
    public String page(Model model) {
        model.addAttribute("pageTitle", "员工工位");
        return "base/employeeStation/list";
    }

    @GetMapping("/api/base/employee-station/page")
    @RequiresPerm("base:station:list")
    @ResponseBody
    public Result<PageResult<EmployeeStationVO>> pageData(EmployeeStationQueryDTO query) {
        return Result.success(employeeStationService.page(query));
    }

    @PostMapping("/api/base/employee-station/add")
    @RequiresPerm("base:station:add")
    @OperLog(title = "员工工位", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<Void> add(@Valid @RequestBody EmployeeStationSaveDTO dto) {
        employeeStationService.add(dto);
        return Result.success();
    }

    @PostMapping("/api/base/employee-station/changePrimary")
    @RequiresPerm("base:station:edit")
    @OperLog(title = "员工工位-主岗调整", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> changePrimary(@Valid @RequestBody EmployeeStationSaveDTO dto) {
        employeeStationService.changePrimary(dto);
        return Result.success();
    }

    @PostMapping("/api/base/employee-station/delete")
    @RequiresPerm("base:station:delete")
    @OperLog(title = "员工工位", businessType = Constants.LOG_BIZ_DELETE)
    @ResponseBody
    public Result<Void> delete(@RequestParam("empId") Long empId, @RequestParam("stationId") Long stationId) {
        employeeStationService.delete(empId, stationId);
        return Result.success();
    }
}