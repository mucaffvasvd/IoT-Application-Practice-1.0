package com.aquames.module.quality.controller;

import com.aquames.common.OptionSanitizer;
import com.aquames.common.Result;
import com.aquames.framework.annotation.RequiresAnyPerm;
import com.aquames.module.base.entity.BasEmployee;
import com.aquames.module.production.vo.WorkOrderVO;
import com.aquames.module.quality.service.QualityService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 质量管理下拉选项接口：工单选项仅对具备质量业务权限的角色开放；当前员工仅返回裁剪后的基础字段。
 */
@RestController
@RequestMapping("/api/quality/options")
public class QualityOptionController {

    private final QualityService qualityService;

    public QualityOptionController(QualityService qualityService) {
        this.qualityService = qualityService;
    }

    @GetMapping("/workOrders")
    @RequiresAnyPerm({"qms:defect:list", "qms:defect:add", "qms:defect:handle",
            "qms:abnormal:list", "qms:abnormal:add", "qms:abnormal:handle",
            "qms:violation:list", "qms:violation:add", "qms:violation:handle",
            "qms:yield:query"})
    @ResponseBody
    public Result<List<WorkOrderVO>> workOrders() {
        return Result.success(qualityService.workOrderOptions());
    }

    @GetMapping("/currentEmployee")
    @ResponseBody
    public Result<BasEmployee> currentEmployee() {
        BasEmployee employee = qualityService.currentEmployee();
        OptionSanitizer.employee(employee);
        return Result.success(employee);
    }
}
