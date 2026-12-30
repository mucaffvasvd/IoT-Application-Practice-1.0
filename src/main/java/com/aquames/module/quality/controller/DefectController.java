package com.aquames.module.quality.controller;

import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.common.Result;
import com.aquames.framework.annotation.OperLog;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.quality.dto.DefectHandleDTO;
import com.aquames.module.quality.dto.DefectQueryDTO;
import com.aquames.module.quality.dto.DefectSaveDTO;
import com.aquames.module.quality.service.QualityService;
import com.aquames.module.quality.vo.DefectVO;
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
 * 质量管理控制器一：残次品管理（/quality/defect）。
 */
@Controller
public class DefectController {

    private final QualityService qualityService;

    public DefectController(QualityService qualityService) {
        this.qualityService = qualityService;
    }

    @GetMapping("/quality/defect")
    @RequiresPerm("qms:defect:list")
    public String page(Model model) {
        model.addAttribute("pageTitle", "残次品管理");
        return "quality/defect/list";
    }

    @GetMapping("/api/quality/defect/page")
    @RequiresPerm("qms:defect:list")
    @ResponseBody
    public Result<PageResult<DefectVO>> pageData(DefectQueryDTO query) {
        return Result.success(qualityService.pageDefects(query));
    }

    @GetMapping("/api/quality/defect/{defectId}")
    @RequiresPerm("qms:defect:list")
    @ResponseBody
    public Result<DefectVO> detail(@PathVariable("defectId") Long defectId) {
        return Result.success(qualityService.getDefect(defectId));
    }

    @PostMapping("/api/quality/defect/add")
    @RequiresPerm("qms:defect:add")
    @OperLog(title = "残次品管理", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<Void> add(@Valid @RequestBody DefectSaveDTO dto) {
        qualityService.addDefect(dto);
        return Result.success();
    }

    @PostMapping("/api/quality/defect/handle")
    @RequiresPerm("qms:defect:edit")
    @OperLog(title = "残次品管理-处理", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> handle(@Valid @RequestBody DefectHandleDTO dto) {
        qualityService.handleDefect(dto);
        return Result.success();
    }

    @PostMapping("/api/quality/defect/delete")
    @RequiresPerm("qms:defect:delete")
    @OperLog(title = "残次品管理", businessType = Constants.LOG_BIZ_DELETE)
    @ResponseBody
    public Result<Void> delete(@RequestParam("defectId") Long defectId) {
        qualityService.deleteDefect(defectId);
        return Result.success();
    }
}
