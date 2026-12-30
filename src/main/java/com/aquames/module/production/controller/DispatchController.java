package com.aquames.module.production.controller;

import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.common.Result;
import com.aquames.framework.annotation.OperLog;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.production.dto.DispatchQueryDTO;
import com.aquames.module.production.dto.DispatchSaveDTO;
import com.aquames.module.production.service.DispatchService;
import com.aquames.module.production.vo.DispatchVO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.validation.Valid;

/**
 * 生产管理控制器三：派工任务（/production/dispatch）。
 */
@Controller
public class DispatchController {

    private final DispatchService dispatchService;

    public DispatchController(DispatchService dispatchService) {
        this.dispatchService = dispatchService;
    }

    @GetMapping("/production/dispatch")
    @RequiresPerm("prod:dispatch:list")
    public String page(Model model) {
        model.addAttribute("pageTitle", "派工任务");
        return "production/dispatch/list";
    }

    @GetMapping("/api/production/dispatch/page")
    @RequiresPerm("prod:dispatch:list")
    @ResponseBody
    public Result<PageResult<DispatchVO>> pageData(DispatchQueryDTO query) {
        return Result.success(dispatchService.page(query));
    }

    @GetMapping("/api/production/dispatch/{dispatchId}")
    @RequiresPerm("prod:dispatch:list")
    @ResponseBody
    public Result<DispatchVO> detail(@PathVariable("dispatchId") Long dispatchId) {
        return Result.success(dispatchService.getById(dispatchId));
    }

    @PostMapping("/api/production/dispatch/add")
    @RequiresPerm("prod:dispatch:add")
    @OperLog(title = "派工任务", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<Void> add(@Valid @RequestBody DispatchSaveDTO dto) {
        dispatchService.add(dto);
        return Result.success();
    }

    @PostMapping("/api/production/dispatch/edit")
    @RequiresPerm("prod:dispatch:edit")
    @OperLog(title = "派工任务", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> edit(@Valid @RequestBody DispatchSaveDTO dto) {
        dispatchService.update(dto);
        return Result.success();
    }
}
