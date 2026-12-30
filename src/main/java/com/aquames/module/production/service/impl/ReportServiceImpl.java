package com.aquames.module.production.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.Constants;
import com.aquames.common.DateUtils;
import com.aquames.common.PageResult;
import com.aquames.framework.security.SecurityUtils;
import com.aquames.module.base.entity.BasEmployee;
import com.aquames.module.base.entity.BasOrganization;
import com.aquames.module.base.mapper.EmployeeMapper;
import com.aquames.module.base.mapper.OrgMapper;
import com.aquames.module.process.dto.ProcessStationQueryDTO;
import com.aquames.module.process.mapper.ProcessStationMapper;
import com.aquames.module.process.vo.ProcessStationVO;
import com.aquames.module.production.dto.ReportQueryDTO;
import com.aquames.module.production.dto.ReportSaveDTO;
import com.aquames.module.production.entity.ProductionReport;
import com.aquames.module.production.entity.WorkOrder;
import com.aquames.module.production.entity.WorkOrderProcess;
import com.aquames.module.production.mapper.DispatchMapper;
import com.aquames.module.production.mapper.ReportMapper;
import com.aquames.module.production.mapper.WorkOrderMapper;
import com.aquames.module.production.mapper.WorkOrderProcessMapper;
import com.aquames.module.production.service.ReportService;
import com.aquames.module.production.service.WorkOrderService;
import com.aquames.module.production.vo.ReportSumVO;
import com.aquames.module.production.vo.ReportVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 生产报工服务实现：报工校验、原子累计工序完工数量、同步工单完工/合格数量与删除重算。
 */
@Service
public class ReportServiceImpl implements ReportService {

    private final ReportMapper reportMapper;
    private final WorkOrderMapper workOrderMapper;
    private final WorkOrderProcessMapper workOrderProcessMapper;
    private final EmployeeMapper employeeMapper;
    private final OrgMapper orgMapper;
    private final ProcessStationMapper processStationMapper;
    private final DispatchMapper dispatchMapper;
    private final WorkOrderService workOrderService;

    public ReportServiceImpl(ReportMapper reportMapper, WorkOrderMapper workOrderMapper,
                             WorkOrderProcessMapper workOrderProcessMapper, EmployeeMapper employeeMapper,
                             OrgMapper orgMapper, ProcessStationMapper processStationMapper,
                             DispatchMapper dispatchMapper, WorkOrderService workOrderService) {
        this.reportMapper = reportMapper;
        this.workOrderMapper = workOrderMapper;
        this.workOrderProcessMapper = workOrderProcessMapper;
        this.employeeMapper = employeeMapper;
        this.orgMapper = orgMapper;
        this.processStationMapper = processStationMapper;
        this.dispatchMapper = dispatchMapper;
        this.workOrderService = workOrderService;
    }

    @Override
    public PageResult<ReportVO> page(ReportQueryDTO query) {
        query.setWoNo(trimToNull(query.getWoNo()));
        query.setProcessName(trimToNull(query.getProcessName()));
        query.setEmpName(trimToNull(query.getEmpName()));
        query.setStartDate(normalizeDate(query.getStartDate()));
        query.setEndDate(normalizeDate(query.getEndDate()));
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<ReportVO> list = reportMapper.selectReportList(query);
        PageInfo<ReportVO> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    public ReportVO getById(Long reportId) {
        ReportVO vo = reportMapper.selectReportVoById(reportId);
        if (vo == null) {
            throw new BusinessException("报工记录不存在");
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reportWork(ReportSaveDTO dto) {
        int total = dto.getTotalPieces() == null ? 0 : dto.getTotalPieces();
        int good = dto.getGoodPieces() == null ? 0 : dto.getGoodPieces();
        int defect = dto.getDefectPieces() == null ? 0 : dto.getDefectPieces();
        if (total <= 0) {
            throw new BusinessException("总片数必须大于 0");
        }
        if (good < 0 || defect < 0) {
            throw new BusinessException("成品片数与残次片数不能为负数");
        }
        if (good > total) {
            throw new BusinessException("成品片数不能超过总片数");
        }
        if (good + defect > total) {
            throw new BusinessException("成品片数与残次片数之和不能超过总片数");
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime reportTime = parseReportTime(dto.getReportTime(), now);

        WorkOrder wo = workOrderMapper.selectById(dto.getWoId());
        if (wo == null) {
            throw new BusinessException("工单不存在");
        }
        if (wo.getWoStatus() == null || wo.getWoStatus() == Constants.WO_STATUS_DRAFT) {
            throw new BusinessException("工单尚未发布，不能报工");
        }
        if (wo.getWoStatus() != Constants.WO_STATUS_PUBLISHED && wo.getWoStatus() != Constants.WO_STATUS_PRODUCING) {
            throw new BusinessException("工单已完工或已关闭，不能报工");
        }
        WorkOrderProcess wop = workOrderProcessMapper.selectById(dto.getWoProcessId());
        if (wop == null) {
            throw new BusinessException("工单工序不存在");
        }
        if (!wo.getWoId().equals(wop.getWoId())) {
            throw new BusinessException("所选工单工序不属于该工单");
        }
        if (wop.getStatus() != null && wop.getStatus() == Constants.WOP_STATUS_DONE) {
            throw new BusinessException("该工序已完工，不能继续报工");
        }
        BasEmployee employee = employeeMapper.selectByEmpId(dto.getEmpId());
        if (employee == null) {
            throw new BusinessException("员工不存在");
        }
        if (employee.getStatus() == null || employee.getStatus() != 0) {
            throw new BusinessException("员工「" + employee.getEmpName() + "」已离职，不能报工");
        }
        BasOrganization station = orgMapper.selectById(dto.getStationId());
        if (station == null) {
            throw new BusinessException("工位不存在");
        }
        if (station.getOrgType() == null || station.getOrgType() != Constants.ORG_TYPE_WORKSTATION) {
            throw new BusinessException("报工必须选择组织类型为「工位」的节点");
        }
        if (station.getStatus() != null && station.getStatus() != 0) {
            throw new BusinessException("工位「" + station.getOrgName() + "」已停用，不能报工");
        }
        boolean bound = false;
        for (BasEmployee e : employeeMapper.selectByStationId(dto.getStationId())) {
            if (e.getEmpId().equals(dto.getEmpId())) {
                bound = true;
                break;
            }
        }
        if (!bound) {
            throw new BusinessException("员工「" + employee.getEmpName() + "」未绑定所选工位，不能报工");
        }
        ProcessStationQueryDTO psQuery = new ProcessStationQueryDTO();
        psQuery.setProcessId(wop.getProcessId());
        psQuery.setStatus(1);
        List<ProcessStationVO> bindings = processStationMapper.selectProcessStationList(psQuery);
        Set<Long> stationIds = new HashSet<>();
        for (ProcessStationVO b : bindings) {
            stationIds.add(b.getStationId());
        }
        if (stationIds.isEmpty()) {
            throw new BusinessException("该工序未配置启用的工站，不能报工");
        }
        if (station.getParentId() == null || !stationIds.contains(station.getParentId())) {
            throw new BusinessException("所选工位所属工站未配置执行该工序");
        }

        String operator = SecurityUtils.getCurrentUsername();
        if (wo.getWoStatus() == Constants.WO_STATUS_PUBLISHED) {
            workOrderService.startProcess(wop.getWopId(), reportTime);
        }
        ProductionReport report = new ProductionReport();
        report.setWoId(dto.getWoId());
        report.setWoProcessId(wop.getWopId());
        report.setProcessId(wop.getProcessId());
        report.setEmpId(dto.getEmpId());
        report.setStationId(dto.getStationId());
        report.setTotalPieces(total);
        report.setGoodPieces(good);
        report.setDefectPieces(defect);
        report.setWeight(dto.getWeight());
        report.setPalletCount(dto.getPalletCount());
        report.setWorkHours(dto.getWorkHours() == null ? null : dto.getWorkHours().setScale(2, RoundingMode.HALF_UP));
        report.setReportTime(reportTime);
        report.setSource(dto.getSource() == null ? Constants.REPORT_SOURCE_MANUAL : dto.getSource());
        report.setRemark(trimToNull(dto.getRemark()));
        report.setCreateBy(operator);
        report.setCreateTime(now);
        report.setUpdateBy(operator);
        report.setUpdateTime(now);
        reportMapper.insert(report);

        // 条件原子更新：已完工、并发变化或累计超过计划数量时影响行数为 0
        int affected = workOrderProcessMapper.updateReportAggregate(wop.getWopId(),
                BigDecimal.valueOf(total), BigDecimal.valueOf(good), BigDecimal.valueOf(defect),
                reportTime, operator, now);
        if (affected != 1) {
            throw new BusinessException("该工序已完工或累计报工数量将超过计划数量，请刷新后重试");
        }
        WorkOrderProcess updated = workOrderProcessMapper.selectById(wop.getWopId());
        if (updated != null && updated.getStatus() != null && updated.getStatus() == Constants.WOP_STATUS_DONE) {
            dispatchMapper.completeByWopId(wop.getWopId(), operator, now);
        } else {
            dispatchMapper.markRunningByWopId(wop.getWopId(), operator, now);
        }
        workOrderService.syncProgressFromFinalProcess(wo.getWoId(), operator, now);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long reportId) {
        ProductionReport report = reportMapper.selectById(reportId);
        if (report == null) {
            throw new BusinessException("报工记录不存在");
        }
        WorkOrder wo = workOrderMapper.selectById(report.getWoId());
        if (wo == null) {
            throw new BusinessException("工单不存在");
        }
        if (wo.getWoStatus() == null || (wo.getWoStatus() != Constants.WO_STATUS_PUBLISHED
                && wo.getWoStatus() != Constants.WO_STATUS_PRODUCING)) {
            throw new BusinessException("仅已发布或生产中工单的报工记录可删除");
        }
        WorkOrderProcess wop = workOrderProcessMapper.selectById(report.getWoProcessId());
        if (wop == null) {
            throw new BusinessException("工单工序不存在");
        }
        reportMapper.deleteById(reportId);
        ReportSumVO sum = reportMapper.sumByWoProcessId(wop.getWopId());
        BigDecimal finish = sum == null || sum.getFinishQty() == null ? BigDecimal.ZERO : sum.getFinishQty();
        BigDecimal good = sum == null || sum.getGoodQty() == null ? BigDecimal.ZERO : sum.getGoodQty();
        BigDecimal defect = sum == null || sum.getDefectQty() == null ? BigDecimal.ZERO : sum.getDefectQty();
        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        int status;
        LocalDateTime endTime = null;
        if (finish.compareTo(wop.getPlanQty()) >= 0) {
            status = Constants.WOP_STATUS_DONE;
            endTime = wop.getEndTime() == null ? now : wop.getEndTime();
        } else if (finish.compareTo(BigDecimal.ZERO) > 0) {
            status = Constants.WOP_STATUS_RUNNING;
        } else {
            // 全部报工已撤销：工序回退到未开始，并清空开始时间（SQL 中按 status=0 处理）
            status = Constants.WOP_STATUS_NOT_STARTED;
        }
        workOrderProcessMapper.updateAggregates(wop.getWopId(), finish, good, defect, status, endTime, operator, now);
        if (status == Constants.WOP_STATUS_DONE) {
            dispatchMapper.completeByWopId(wop.getWopId(), operator, now);
        } else {
            dispatchMapper.reopenCompletedByWopId(wop.getWopId(), operator, now);
        }
        workOrderService.syncProgressFromFinalProcess(wo.getWoId(), operator, now);
    }

    private LocalDateTime parseReportTime(String text, LocalDateTime fallback) {
        if (text == null || text.trim().isEmpty()) {
            return fallback;
        }
        String s = text.trim().replace('T', ' ');
        if (s.length() == 10) {
            s = s + " 00:00:00";
        } else if (s.length() == 16) {
            s = s + ":00";
        }
        try {
            return DateUtils.parseDateTime(s);
        } catch (DateTimeParseException e) {
            throw new BusinessException("报工时间格式不正确，应为 yyyy-MM-dd HH:mm");
        }
    }

    private static String trimToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }

    private static String normalizeDate(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }
}
