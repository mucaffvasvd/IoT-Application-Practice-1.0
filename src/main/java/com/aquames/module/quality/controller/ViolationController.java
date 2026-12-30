package com.aquames.module.quality.controller;

import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.common.Result;
import com.aquames.framework.annotation.OperLog;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.quality.dto.ViolationHandleDTO;
import com.aquames.module.quality.dto.ViolationQueryDTO;
import com.aquames.module.quality.dto.ViolationSaveDTO;
import com.aquames.module.quality.service.QualityService;
import com.aquames.module.quality.vo.ViolationVO;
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
 * 质量管理控制器二：违规记录（/quality/violation）。
 */
@Controller
public class ViolationController {

    private final QualityService qualityService;

    public ViolationController(QualityService qualityService) {
        this.qualityService = qualityService;
    }

    @GetMapping("/quality/violation")
    @RequiresPerm("qms:violation:list")
    public String page(Model model) {
        model.addAttribute("pageTitle", "违规记录");
        return "quality/violation/list";
    }

    @GetMapping("/api/quality/violation/page")
    @RequiresPerm("qms:violation:list")
    @ResponseBody
    public Result<PageResult<ViolationVO>> pageData(ViolationQueryDTO query) {
        return Result.success(qualityService.pageViolations(query));
    }

    @GetMapping("/api/quality/violation/{violationId}")
    @RequiresPerm("qms:violation:list")
    @ResponseBody
    public Result<ViolationVO> detail(@PathVariable("violationId") Long violationId) {
        return Result.success(qualityService.getViolation(violationId));
    }

    @PostMapping("/api/quality/violation/add")
    @RequiresPerm("qms:violation:add")
    @OperLog(title = "违规记录", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<Void> add(@Valid @RequestBody ViolationSaveDTO dto) {
        qualityService.addViolation(dto);
        return Result.success();
    }

    @PostMapping("/api/quality/violation/handle")
    @RequiresPerm("qms:violation:edit")
    @OperLog(title = "违规记录-处理", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> handle(@Valid @RequestBody ViolationHandleDTO dto) {
        qualityService.handleViolation(dto);
        return Result.success();
    }

    @PostMapping("/api/quality/violation/delete")
    @RequiresPerm("qms:violation:delete")
    @OperLog(title = "违规记录", businessType = Constants.LOG_BIZ_DELETE)
    @ResponseBody
    public Result<Void> delete(@RequestParam("violationId") Long violationId) {
        qualityService.deleteViolation(violationId);
        return Result.success();
    }
}
