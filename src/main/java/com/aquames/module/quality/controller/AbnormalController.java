package com.aquames.module.quality.controller;

import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.common.Result;
import com.aquames.framework.annotation.OperLog;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.quality.dto.AbnormalHandleDTO;
import com.aquames.module.quality.dto.AbnormalQueryDTO;
import com.aquames.module.quality.dto.AbnormalSaveDTO;
import com.aquames.module.quality.service.QualityService;
import com.aquames.module.quality.vo.AbnormalVO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.validation.Valid;

/**
 * 质量管理控制器三：异常工序（/quality/abnormal）。
 */
@Controller
public class AbnormalController {

    private final QualityService qualityService;

    public AbnormalController(QualityService qualityService) {
        this.qualityService = qualityService;
    }

    @GetMapping("/quality/abnormal")
    @RequiresPerm("qms:abnormal:list")
    public String page(Model model) {
        model.addAttribute("pageTitle", "异常工序");
        return "quality/abnormal/list";
    }

    @GetMapping("/api/quality/abnormal/page")
    @RequiresPerm("qms:abnormal:list")
    @ResponseBody
    public Result<PageResult<AbnormalVO>> pageData(AbnormalQueryDTO query) {
        return Result.success(qualityService.pageAbnormals(query));
    }

    @GetMapping("/api/quality/abnormal/{abnormalId}")
    @RequiresPerm("qms:abnormal:list")
    @ResponseBody
    public Result<AbnormalVO> detail(@PathVariable("abnormalId") Long abnormalId) {
        return Result.success(qualityService.getAbnormal(abnormalId));
    }

    @PostMapping("/api/quality/abnormal/add")
    @RequiresPerm("qms:abnormal:add")
    @OperLog(title = "异常工序", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<Void> add(@Valid @RequestBody AbnormalSaveDTO dto) {
        qualityService.addAbnormal(dto);
        return Result.success();
    }

    @PostMapping("/api/quality/abnormal/handle")
    @RequiresPerm("qms:abnormal:handle")
    @OperLog(title = "异常工序-处理", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> handle(@Valid @RequestBody AbnormalHandleDTO dto) {
        qualityService.handleAbnormal(dto);
        return Result.success();
    }
}
