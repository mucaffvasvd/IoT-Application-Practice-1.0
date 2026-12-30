package com.aquames.module.production.controller;

import com.aquames.common.Constants;
import com.aquames.common.Result;
import com.aquames.module.base.entity.BasEmployee;
import com.aquames.module.base.entity.BasOrganization;
import com.aquames.module.base.mapper.EmployeeMapper;
import com.aquames.module.base.mapper.OrgMapper;
import com.aquames.module.process.dto.ProcessStationQueryDTO;
import com.aquames.module.process.mapper.ProcessStationMapper;
import com.aquames.module.process.vo.ProcessStationVO;
import com.aquames.module.production.mapper.WorkOrderMapper;
import com.aquames.module.production.mapper.WorkOrderProcessMapper;
import com.aquames.module.production.vo.WorkOrderProcessVO;
import com.aquames.module.production.vo.WorkOrderVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 生产管理公共下拉选项接口（登录即可访问，供派工/上岗/报工页面选择工单、工序、工位与员工）。
 */
@RestController
public class ProductionOptionController {

    private final WorkOrderMapper workOrderMapper;
    private final WorkOrderProcessMapper workOrderProcessMapper;
    private final ProcessStationMapper processStationMapper;
    private final OrgMapper orgMapper;
    private final EmployeeMapper employeeMapper;

    public ProductionOptionController(WorkOrderMapper workOrderMapper, WorkOrderProcessMapper workOrderProcessMapper,
                                      ProcessStationMapper processStationMapper, OrgMapper orgMapper,
                                      EmployeeMapper employeeMapper) {
        this.workOrderMapper = workOrderMapper;
        this.workOrderProcessMapper = workOrderProcessMapper;
        this.processStationMapper = processStationMapper;
        this.orgMapper = orgMapper;
        this.employeeMapper = employeeMapper;
    }

    @GetMapping("/api/production/options/workOrders")
    @ResponseBody
    public Result<List<WorkOrderVO>> workOrders(@RequestParam(value = "activeOnly", required = false) Boolean activeOnly) {
        return Result.success(workOrderMapper.selectOptions(activeOnly != null && activeOnly));
    }

    @GetMapping("/api/production/options/woProcesses")
    @ResponseBody
    public Result<List<WorkOrderProcessVO>> woProcesses(@RequestParam("woId") Long woId,
                                                        @RequestParam(value = "activeOnly", required = false) Boolean activeOnly) {
        List<WorkOrderProcessVO> list = workOrderProcessMapper.selectByWoId(woId);
        if (activeOnly != null && activeOnly) {
            List<WorkOrderProcessVO> filtered = new ArrayList<>();
            for (WorkOrderProcessVO p : list) {
                if (p.getStatus() == null || p.getStatus() != Constants.WOP_STATUS_DONE) {
                    filtered.add(p);
                }
            }
            return Result.success(filtered);
        }
        return Result.success(list);
    }

    @GetMapping("/api/production/options/stations")
    @ResponseBody
    public Result<List<BasOrganization>> stations(@RequestParam("processId") Long processId) {
        ProcessStationQueryDTO query = new ProcessStationQueryDTO();
        query.setProcessId(processId);
        query.setStatus(1);
        List<ProcessStationVO> bindings = processStationMapper.selectProcessStationList(query);
        Set<Long> stationIds = new HashSet<>();
        for (ProcessStationVO b : bindings) {
            stationIds.add(b.getStationId());
        }
        List<BasOrganization> result = new ArrayList<>();
        if (!stationIds.isEmpty()) {
            for (BasOrganization org : orgMapper.selectAllOrdered()) {
                if (org.getOrgType() != null && org.getOrgType() == Constants.ORG_TYPE_WORKSTATION
                        && org.getStatus() != null && org.getStatus() == 0
                        && org.getParentId() != null && stationIds.contains(org.getParentId())) {
                    result.add(org);
                }
            }
        }
        return Result.success(result);
    }

    @GetMapping("/api/production/options/employees")
    @ResponseBody
    public Result<List<BasEmployee>> employees(@RequestParam("stationId") Long stationId) {
        return Result.success(employeeMapper.selectByStationId(stationId));
    }
}
