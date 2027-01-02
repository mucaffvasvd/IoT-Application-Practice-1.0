package com.aquames.module.equipment.controller;

import com.aquames.common.Result;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.equipment.dto.DiagnosisRequestDTO;
import com.aquames.module.equipment.service.DiagnosisService;
import com.aquames.module.equipment.vo.DiagnosisResultVO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.validation.Valid;

/**
 * 故障诊断辅助控制器：独立页面 /equipment/diagnosis 与规则分析接口。
 */
@Controller
public class DiagnosisController {

    private final DiagnosisService diagnosisService;

    public DiagnosisController(DiagnosisService diagnosisService) {
        this.diagnosisService = diagnosisService;
    }

    @GetMapping("/equipment/diagnosis")
    @RequiresPerm("eqm:diagnosis:list")
    public String page(Model model) {
        model.addAttribute("pageTitle", "故障诊断");
        return "equipment/diagnosis/list";
    }

    @PostMapping("/api/equipment/diagnosis/analyze")
    @RequiresPerm("eqm:diagnosis:list")
    @ResponseBody
    public Result<DiagnosisResultVO> analyze(@Valid @RequestBody DiagnosisRequestDTO dto) {
        return Result.success(diagnosisService.analyze(dto));
    }
}
