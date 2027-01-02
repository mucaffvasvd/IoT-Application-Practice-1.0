package com.aquames.module.base.controller;

import com.aquames.common.Constants;
import com.aquames.common.OptionSanitizer;
import com.aquames.common.PageResult;
import com.aquames.common.Result;
import com.aquames.framework.annotation.OperLog;
import com.aquames.framework.annotation.RequiresAnyPerm;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.base.dto.EmployeeQueryDTO;
import com.aquames.module.base.dto.EmployeeSaveDTO;
import com.aquames.module.base.entity.BasEmployee;
import com.aquames.module.base.service.EmployeeService;
import com.aquames.module.base.vo.EmployeeVO;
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
 * 员工档案控制器：页面 /base/employee，接口 /api/base/employee/*。
 */
@Controller
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping("/base/employee")
    @RequiresPerm("base:employee:list")
    public String page(Model model) {
        model.addAttribute("pageTitle", "员工档案");
        return "base/employee/list";
    }

    @GetMapping("/api/base/employee/page")
    @RequiresPerm("base:employee:list")
    @ResponseBody
    public Result<PageResult<EmployeeVO>> pageData(EmployeeQueryDTO query) {
        return Result.success(employeeService.page(query));
    }

    @GetMapping("/api/base/employee/options")
    @RequiresAnyPerm({"base:employee:list", "base:station:list", "base:station:add", "base:station:edit",
            "eqm:plan:list", "eqm:fault:list", "eqm:fault:add",
            "prod:attendance:list", "prod:attendance:add", "prod:attendance:edit",
            "qms:defect:list", "qms:defect:add", "qms:defect:handle",
            "qms:abnormal:list", "qms:abnormal:add", "qms:violation:list", "qms:violation:add",
            "qms:yield:query"})
    @ResponseBody
    public Result<List<BasEmployee>> options() {
        List<BasEmployee> list = employeeService.options();
        for (BasEmployee employee : list) {
            OptionSanitizer.employee(employee);
        }
        return Result.success(list);
    }

    @GetMapping("/api/base/employee/{empId}")
    @RequiresPerm("base:employee:list")
    @ResponseBody
    public Result<EmployeeVO> detail(@PathVariable("empId") Long empId) {
        return Result.success(employeeService.getById(empId));
    }

    @PostMapping("/api/base/employee/add")
    @RequiresPerm("base:employee:add")
    @OperLog(title = "员工档案", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<Void> add(@Valid @RequestBody EmployeeSaveDTO dto) {
        employeeService.add(dto);
        return Result.success();
    }

    @PostMapping("/api/base/employee/edit")
    @RequiresPerm("base:employee:edit")
    @OperLog(title = "员工档案", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> edit(@Valid @RequestBody EmployeeSaveDTO dto) {
        employeeService.update(dto);
        return Result.success();
    }

    @PostMapping("/api/base/employee/delete")
    @RequiresPerm("base:employee:delete")
    @OperLog(title = "员工档案", businessType = Constants.LOG_BIZ_DELETE)
    @ResponseBody
    public Result<Void> delete(@RequestParam("empId") Long empId) {
        employeeService.delete(empId);
        return Result.success();
    }
}