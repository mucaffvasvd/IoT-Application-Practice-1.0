package com.aquames.module.process.controller;

import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.common.Result;
import com.aquames.framework.annotation.OperLog;
import com.aquames.framework.annotation.RequiresAnyPerm;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.process.dto.RouteProcessQueryDTO;
import com.aquames.module.process.dto.RouteProcessSaveDTO;
import com.aquames.module.process.dto.RouteQueryDTO;
import com.aquames.module.process.dto.RouteSaveDTO;
import com.aquames.module.process.service.RouteService;
import com.aquames.module.process.vo.RouteProcessVO;
import com.aquames.module.process.vo.RouteVO;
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
 * 工艺管理控制器二：工艺路线（/process/route）与路线工序（/process/route-process）。
 */
@Controller
public class RouteController {

    private final RouteService routeService;

    public RouteController(RouteService routeService) {
        this.routeService = routeService;
    }

    /* ---------------- 工艺路线 ---------------- */

    @GetMapping("/process/route")
    @RequiresPerm("prc:route:list")
    public String routePage(Model model) {
        model.addAttribute("pageTitle", "工艺路线");
        return "process/route/list";
    }

    @GetMapping("/api/process/route/page")
    @RequiresPerm("prc:route:list")
    @ResponseBody
    public Result<PageResult<RouteVO>> routePageData(RouteQueryDTO query) {
        return Result.success(routeService.page(query));
    }

    @GetMapping("/api/process/route/options")
    @RequiresAnyPerm({"prc:route:list", "prc:route:add", "prc:route:edit",
            "prc:routeProcess:list", "prc:routeProcess:add", "prc:routeProcess:edit",
            "prod:wo:list", "prod:wo:add", "prod:wo:edit"})
    @ResponseBody
    public Result<List<RouteVO>> routeOptions(@RequestParam(value = "status", required = false) Integer status) {
        return Result.success(routeService.options(status));
    }

    @GetMapping("/api/process/route/{routeId}")
    @RequiresPerm("prc:route:list")
    @ResponseBody
    public Result<RouteVO> routeDetail(@PathVariable("routeId") Long routeId) {
        return Result.success(routeService.getById(routeId));
    }

    @PostMapping("/api/process/route/add")
    @RequiresPerm("prc:route:add")
    @OperLog(title = "工艺路线", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<Void> routeAdd(@Valid @RequestBody RouteSaveDTO dto) {
        routeService.add(dto);
        return Result.success();
    }

    @PostMapping("/api/process/route/edit")
    @RequiresPerm("prc:route:edit")
    @OperLog(title = "工艺路线", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> routeEdit(@Valid @RequestBody RouteSaveDTO dto) {
        routeService.update(dto);
        return Result.success();
    }

    @PostMapping("/api/process/route/delete")
    @RequiresPerm("prc:route:delete")
    @OperLog(title = "工艺路线", businessType = Constants.LOG_BIZ_DELETE)
    @ResponseBody
    public Result<Void> routeDelete(@RequestParam("routeId") Long routeId) {
        routeService.delete(routeId);
        return Result.success();
    }

    @PostMapping("/api/process/route/changeStatus")
    @RequiresPerm("prc:route:enable")
    @OperLog(title = "工艺路线-状态变更", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> routeChangeStatus(@RequestParam("routeId") Long routeId,
                                          @RequestParam("status") Integer status) {
        routeService.changeStatus(routeId, status);
        return Result.success();
    }

    /* ---------------- 路线工序 ---------------- */

    @GetMapping("/process/route-process")
    @RequiresPerm("prc:routeProcess:list")
    public String routeProcessPage(Model model) {
        model.addAttribute("pageTitle", "路线工序");
        return "process/routeProcess/list";
    }

    @GetMapping("/api/process/routeProcess/page")
    @RequiresPerm("prc:routeProcess:list")
    @ResponseBody
    public Result<PageResult<RouteProcessVO>> routeProcessPageData(RouteProcessQueryDTO query) {
        return Result.success(routeService.pageProcess(query));
    }

    @PostMapping("/api/process/routeProcess/add")
    @RequiresPerm("prc:routeProcess:add")
    @OperLog(title = "路线工序", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<Void> routeProcessAdd(@Valid @RequestBody RouteProcessSaveDTO dto) {
        routeService.addProcess(dto);
        return Result.success();
    }

    @PostMapping("/api/process/routeProcess/edit")
    @RequiresPerm("prc:routeProcess:edit")
    @OperLog(title = "路线工序", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> routeProcessEdit(@Valid @RequestBody RouteProcessSaveDTO dto) {
        routeService.updateProcess(dto);
        return Result.success();
    }

    @PostMapping("/api/process/routeProcess/delete")
    @RequiresPerm("prc:routeProcess:delete")
    @OperLog(title = "路线工序", businessType = Constants.LOG_BIZ_DELETE)
    @ResponseBody
    public Result<Void> routeProcessDelete(@RequestParam("rpId") Long rpId) {
        routeService.deleteProcess(rpId);
        return Result.success();
    }
}