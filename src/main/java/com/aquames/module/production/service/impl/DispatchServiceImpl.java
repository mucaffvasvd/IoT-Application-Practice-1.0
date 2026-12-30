package com.aquames.module.production.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.framework.security.LoginUser;
import com.aquames.framework.security.SecurityUtils;
import com.aquames.module.base.entity.BasEmployee;
import com.aquames.module.base.entity.BasOrganization;
import com.aquames.module.base.mapper.EmployeeMapper;
import com.aquames.module.base.mapper.OrgMapper;
import com.aquames.module.process.dto.ProcessStationQueryDTO;
import com.aquames.module.process.mapper.ProcessStationMapper;
import com.aquames.module.process.vo.ProcessStationVO;
import com.aquames.module.production.dto.DispatchQueryDTO;
import com.aquames.module.production.dto.DispatchSaveDTO;
import com.aquames.module.production.entity.Dispatch;
import com.aquames.module.production.entity.WorkOrder;
import com.aquames.module.production.entity.WorkOrderProcess;
import com.aquames.module.production.mapper.DispatchMapper;
import com.aquames.module.production.mapper.WorkOrderMapper;
import com.aquames.module.production.mapper.WorkOrderProcessMapper;
import com.aquames.module.production.service.DispatchService;
import com.aquames.module.production.service.WorkOrderService;
import com.aquames.module.production.vo.DispatchVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 派工任务服务实现：工单工序派工到已绑定员工与工位，校验工序工站配置与派工数量上限。
 */
@Service
public class DispatchServiceImpl implements DispatchService {

    private final DispatchMapper dispatchMapper;
    private final WorkOrderMapper workOrderMapper;
    private final WorkOrderProcessMapper workOrderProcessMapper;
    private final OrgMapper orgMapper;
    private final EmployeeMapper employeeMapper;
    private final ProcessStationMapper processStationMapper;
    private final WorkOrderService workOrderService;

    public DispatchServiceImpl(DispatchMapper dispatchMapper, WorkOrderMapper workOrderMapper,
                               WorkOrderProcessMapper workOrderProcessMapper, OrgMapper orgMapper,
                               EmployeeMapper employeeMapper, ProcessStationMapper processStationMapper,
                               WorkOrderService workOrderService) {
        this.dispatchMapper = dispatchMapper;
        this.workOrderMapper = workOrderMapper;
        this.workOrderProcessMapper = workOrderProcessMapper;
        this.orgMapper = orgMapper;
        this.employeeMapper = employeeMapper;
        this.processStationMapper = processStationMapper;
        this.workOrderService = workOrderService;
    }

    @Override
    public PageResult<DispatchVO> page(DispatchQueryDTO query) {
        query.setWoNo(trimToNull(query.getWoNo()));
        query.setProcessName(trimToNull(query.getProcessName()));
        query.setEmpName(trimToNull(query.getEmpName()));
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<DispatchVO> list = dispatchMapper.selectDispatchList(query);
        PageInfo<DispatchVO> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    public DispatchVO getById(Long dispatchId) {
        DispatchVO vo = dispatchMapper.selectDispatchVoById(dispatchId);
        if (vo == null) {
            throw new BusinessException("派工任务不存在");
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(DispatchSaveDTO dto) {
        WorkOrderProcess wop = validateWopAndWorkOrder(dto.getWoProcessId());
        validateStationAndEmployee(wop.getProcessId(), dto.getStationId(), dto.getEmpId());
        BigDecimal planQty = normalizeQty(dto.getPlanQty());
        BigDecimal dispatched = dispatchMapper.sumActivePlanQty(wop.getWopId(), null);
        if (dispatched.add(planQty).compareTo(wop.getPlanQty()) > 0) {
            BigDecimal remaining = wop.getPlanQty().subtract(dispatched);
            if (remaining.compareTo(BigDecimal.ZERO) < 0) {
                remaining = BigDecimal.ZERO;
            }
            throw new BusinessException("派工数量超过工序可派工数量，剩余可派 " + plain(remaining));
        }
        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        Dispatch dispatch = new Dispatch();
        dispatch.setWoProcessId(wop.getWopId());
        dispatch.setStationId(dto.getStationId());
        dispatch.setEmpId(dto.getEmpId());
        dispatch.setPlanQty(planQty);
        dispatch.setDispatchTime(now);
        dispatch.setDispatcherId(currentUserId());
        dispatch.setStatus(Constants.DISPATCH_PENDING);
        dispatch.setRemark(trimToNull(dto.getRemark()));
        dispatch.setCreateBy(operator);
        dispatch.setCreateTime(now);
        dispatch.setUpdateBy(operator);
        dispatch.setUpdateTime(now);
        dispatchMapper.insert(dispatch);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(DispatchSaveDTO dto) {
        if (dto.getDispatchId() == null) {
            throw new BusinessException("派工任务ID不能为空");
        }
        Dispatch existing = dispatchMapper.selectById(dto.getDispatchId());
        if (existing == null) {
            throw new BusinessException("派工任务不存在");
        }
        int current = existing.getStatus() == null ? -1 : existing.getStatus();
        if (current == Constants.DISPATCH_DONE || current == Constants.DISPATCH_CANCELLED) {
            throw new BusinessException("已完成或已取消的派工不可修改");
        }
        int target = dto.getStatus() == null ? current : dto.getStatus();
        if (current == Constants.DISPATCH_RUNNING && target == Constants.DISPATCH_PENDING) {
            throw new BusinessException("进行中的派工不能退回待接单");
        }
        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();

        boolean assignmentChanged = !existing.getWoProcessId().equals(dto.getWoProcessId())
                || !existing.getStationId().equals(dto.getStationId())
                || !existing.getEmpId().equals(dto.getEmpId())
                || normalizeQty(existing.getPlanQty()).compareTo(normalizeQty(dto.getPlanQty())) != 0;
        if (current == Constants.DISPATCH_RUNNING && assignmentChanged) {
            throw new BusinessException("进行中的派工不可修改工单工序、工位、员工或派工数量");
        }

        WorkOrderProcess wop = validateWopAndWorkOrder(dto.getWoProcessId());
        validateStationAndEmployee(wop.getProcessId(), dto.getStationId(), dto.getEmpId());
        BigDecimal planQty = normalizeQty(dto.getPlanQty());
        BigDecimal dispatched = dispatchMapper.sumActivePlanQty(wop.getWopId(), existing.getDispatchId());
        if (dispatched.add(planQty).compareTo(wop.getPlanQty()) > 0) {
            BigDecimal remaining = wop.getPlanQty().subtract(dispatched);
            if (remaining.compareTo(BigDecimal.ZERO) < 0) {
                remaining = BigDecimal.ZERO;
            }
            throw new BusinessException("派工数量超过工序可派工数量，剩余可派 " + plain(remaining));
        }

        Dispatch update = new Dispatch();
        update.setDispatchId(existing.getDispatchId());
        update.setWoProcessId(dto.getWoProcessId());
        update.setStationId(dto.getStationId());
        update.setEmpId(dto.getEmpId());
        update.setPlanQty(planQty);
        update.setStatus(target);
        update.setRemark(trimToNull(dto.getRemark()));
        update.setUpdateBy(operator);
        update.setUpdateTime(now);
        dispatchMapper.update(update);

        if (current == Constants.DISPATCH_PENDING
                && (target == Constants.DISPATCH_RUNNING || target == Constants.DISPATCH_DONE)) {
            // 首次派工开工：推进工序、工单与订单到生产中
            workOrderService.startProcess(wop.getWopId(), now);
        }
    }

    private WorkOrderProcess validateWopAndWorkOrder(Long wopId) {
        WorkOrderProcess wop = workOrderProcessMapper.selectById(wopId);
        if (wop == null) {
            throw new BusinessException("工单工序不存在");
        }
        WorkOrder wo = workOrderMapper.selectById(wop.getWoId());
        if (wo == null) {
            throw new BusinessException("工单不存在");
        }
        if (wo.getWoStatus() == null
                || (wo.getWoStatus() != Constants.WO_STATUS_PUBLISHED && wo.getWoStatus() != Constants.WO_STATUS_PRODUCING)) {
            throw new BusinessException("仅已发布或生产中的工单可派工");
        }
        if (wop.getStatus() != null && wop.getStatus() == Constants.WOP_STATUS_DONE) {
            throw new BusinessException("该工序已完工，不能派工");
        }
        return wop;
    }

    private void validateStationAndEmployee(Long processId, Long stationId, Long empId) {
        BasOrganization station = orgMapper.selectById(stationId);
        if (station == null) {
            throw new BusinessException("工位不存在");
        }
        if (station.getOrgType() == null || station.getOrgType() != Constants.ORG_TYPE_WORKSTATION) {
            throw new BusinessException("派工必须选择组织类型为「工位」的节点");
        }
        if (station.getStatus() != null && station.getStatus() != 0) {
            throw new BusinessException("工位「" + station.getOrgName() + "」已停用，不能派工");
        }
        ProcessStationQueryDTO query = new ProcessStationQueryDTO();
        query.setProcessId(processId);
        query.setStatus(1);
        List<ProcessStationVO> bindings = processStationMapper.selectProcessStationList(query);
        Set<Long> stationIds = new HashSet<>();
        for (ProcessStationVO b : bindings) {
            stationIds.add(b.getStationId());
        }
        if (stationIds.isEmpty()) {
            throw new BusinessException("该工序未配置启用的工站，不能派工");
        }
        if (station.getParentId() == null || !stationIds.contains(station.getParentId())) {
            throw new BusinessException("所选工位所属工站未配置执行该工序");
        }
        BasEmployee employee = employeeMapper.selectByEmpId(empId);
        if (employee == null) {
            throw new BusinessException("员工不存在");
        }
        if (employee.getStatus() == null || employee.getStatus() != 0) {
            throw new BusinessException("员工「" + employee.getEmpName() + "」已离职，不能派工");
        }
        boolean bound = false;
        for (BasEmployee e : employeeMapper.selectByStationId(stationId)) {
            if (e.getEmpId().equals(empId)) {
                bound = true;
                break;
            }
        }
        if (!bound) {
            throw new BusinessException("员工「" + employee.getEmpName() + "」未绑定所选工位，不能派工");
        }
    }

    private Long currentUserId() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null || loginUser.getUserId() == null) {
            throw new BusinessException("未获取到当前登录用户");
        }
        return loginUser.getUserId();
    }

    private BigDecimal normalizeQty(BigDecimal qty) {
        if (qty == null || qty.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("派工数量必须大于 0");
        }
        return qty.setScale(4, java.math.RoundingMode.HALF_UP);
    }

    private static String plain(BigDecimal value) {
        return value == null ? "0" : value.stripTrailingZeros().toPlainString();
    }

    private static String trimToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }
}
