package com.aquames.module.production.controller;

import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.common.Result;
import com.aquames.framework.annotation.OperLog;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.production.dto.AttendanceCheckInDTO;
import com.aquames.module.production.dto.AttendanceQueryDTO;
import com.aquames.module.production.service.AttendanceService;
import com.aquames.module.production.vo.AttendanceVO;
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
 * 生产管理控制器四：上岗记录（/production/attendance）。
 */
@Controller
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping("/production/attendance")
    @RequiresPerm("prod:attendance:list")
    public String page(Model model) {
        model.addAttribute("pageTitle", "上岗记录");
        return "production/attendance/list";
    }

    @GetMapping("/api/production/attendance/page")
    @RequiresPerm("prod:attendance:list")
    @ResponseBody
    public Result<PageResult<AttendanceVO>> pageData(AttendanceQueryDTO query) {
        return Result.success(attendanceService.page(query));
    }

    @GetMapping("/api/production/attendance/{attId}")
    @RequiresPerm("prod:attendance:list")
    @ResponseBody
    public Result<AttendanceVO> detail(@PathVariable("attId") Long attId) {
        return Result.success(attendanceService.getById(attId));
    }

    @PostMapping("/api/production/attendance/checkIn")
    @RequiresPerm("prod:attendance:add")
    @OperLog(title = "上岗登记", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<Void> checkIn(@Valid @RequestBody AttendanceCheckInDTO dto) {
        attendanceService.checkIn(dto);
        return Result.success();
    }

    @PostMapping("/api/production/attendance/checkOut")
    @RequiresPerm("prod:attendance:edit")
    @OperLog(title = "下岗登记", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> checkOut(@RequestParam("attId") Long attId) {
        attendanceService.checkOut(attId);
        return Result.success();
    }
}
