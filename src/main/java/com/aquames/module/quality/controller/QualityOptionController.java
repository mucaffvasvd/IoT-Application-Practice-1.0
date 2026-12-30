package com.aquames.module.quality.controller;

import com.aquames.common.Result;
import com.aquames.module.base.entity.BasEmployee;
import com.aquames.module.production.vo.WorkOrderVO;
import com.aquames.module.quality.service.QualityService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 质量管理下拉选项接口（登录即可访问）。
 */
@RestController
@RequestMapping("/api/quality/options")
public class QualityOptionController {

    private final QualityService qualityService;

    public QualityOptionController(QualityService qualityService) {
        this.qualityService = qualityService;
    }

    @GetMapping("/workOrders")
    @ResponseBody
    public Result<List<WorkOrderVO>> workOrders() {
        return Result.success(qualityService.workOrderOptions());
    }

    @GetMapping("/currentEmployee")
    @ResponseBody
    public Result<BasEmployee> currentEmployee() {
        return Result.success(qualityService.currentEmployee());
    }
}
