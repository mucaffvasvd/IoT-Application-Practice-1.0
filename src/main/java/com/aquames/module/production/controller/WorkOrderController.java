package com.aquames.module.production.controller;

import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.common.Result;
import com.aquames.framework.annotation.OperLog;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.production.dto.WorkOrderQueryDTO;
import com.aquames.module.production.dto.WorkOrderSaveDTO;
import com.aquames.module.production.service.WorkOrderService;
import com.aquames.module.production.vo.WorkOrderDetailVO;
import com.aquames.module.production.vo.WorkOrderVO;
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
 * 生产管理控制器二：生产工单（/production/work-order）及工单详情页。
 */
@Controller
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    public WorkOrderController(WorkOrderService workOrderService) {
        this.workOrderService = workOrderService;
    }

    @GetMapping("/production/work-order")
    @RequiresPerm("prod:wo:list")
    public String page(Model model) {
        model.addAttribute("pageTitle", "生产工单");
        return "production/workOrder/list";
    }

    @GetMapping("/production/work-order/{woId}")
    @RequiresPerm("prod:wo:list")
    public String detailPage(@PathVariable("woId") Long woId, Model model) {
        model.addAttribute("pageTitle", "工单详情");
        model.addAttribute("woId", woId);
        return "production/workOrder/detail";
    }

    @GetMapping("/api/production/workOrder/page")
    @RequiresPerm("prod:wo:list")
    @ResponseBody
    public Result<PageResult<WorkOrderVO>> pageData(WorkOrderQueryDTO query) {
        return Result.success(workOrderService.page(query));
    }

    @GetMapping("/api/production/workOrder/{woId}")
    @RequiresPerm("prod:wo:list")
    @ResponseBody
    public Result<WorkOrderDetailVO> detail(@PathVariable("woId") Long woId) {
        return Result.success(workOrderService.detail(woId));
    }

    @PostMapping("/api/production/workOrder/add")
    @RequiresPerm("prod:wo:add")
    @OperLog(title = "生产工单", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<Void> add(@Valid @RequestBody WorkOrderSaveDTO dto) {
        workOrderService.add(dto);
        return Result.success();
    }

    @PostMapping("/api/production/workOrder/edit")
    @RequiresPerm("prod:wo:edit")
    @OperLog(title = "生产工单", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> edit(@Valid @RequestBody WorkOrderSaveDTO dto) {
        workOrderService.update(dto);
        return Result.success();
    }

    @PostMapping("/api/production/workOrder/delete")
    @RequiresPerm("prod:wo:delete")
    @OperLog(title = "生产工单-删除草稿", businessType = Constants.LOG_BIZ_DELETE)
    @ResponseBody
    public Result<Void> delete(@RequestParam("woId") Long woId) {
        workOrderService.delete(woId);
        return Result.success();
    }

    @PostMapping("/api/production/workOrder/publish")
    @RequiresPerm("prod:wo:publish")
    @OperLog(title = "生产工单-发布", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> publish(@RequestParam("woId") Long woId) {
        workOrderService.publish(woId);
        return Result.success();
    }

    @PostMapping("/api/production/workOrder/changeStatus")
    @RequiresPerm("prod:wo:changeStatus")
    @OperLog(title = "生产工单-状态流转", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> changeStatus(@RequestParam("woId") Long woId, @RequestParam("target") Integer target) {
        workOrderService.changeStatus(woId, target);
        return Result.success();
    }
}
