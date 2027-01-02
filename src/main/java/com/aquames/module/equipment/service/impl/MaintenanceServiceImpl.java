package com.aquames.module.equipment.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.Constants;
import com.aquames.common.DateUtils;
import com.aquames.common.PageResult;
import com.aquames.framework.security.LoginUser;
import com.aquames.framework.security.SecurityUtils;
import com.aquames.module.base.entity.BasEmployee;
import com.aquames.module.base.mapper.EmployeeMapper;
import com.aquames.module.equipment.dto.FaultQueryDTO;
import com.aquames.module.equipment.dto.FaultSaveDTO;
import com.aquames.module.equipment.dto.PlanExecuteDTO;
import com.aquames.module.equipment.dto.PlanQueryDTO;
import com.aquames.module.equipment.dto.PlanSaveDTO;
import com.aquames.module.equipment.dto.RecordQueryDTO;
import com.aquames.module.equipment.dto.RepairFinishDTO;
import com.aquames.module.equipment.dto.RepairQueryDTO;
import com.aquames.module.equipment.entity.EqmEquipment;
import com.aquames.module.equipment.entity.FaultReport;
import com.aquames.module.equipment.entity.MaintenancePlan;
import com.aquames.module.equipment.entity.MaintenanceRecord;
import com.aquames.module.equipment.entity.RepairOrder;
import com.aquames.module.equipment.mapper.EquipmentMapper;
import com.aquames.module.equipment.mapper.FaultReportMapper;
import com.aquames.module.equipment.mapper.MaintenancePlanMapper;
import com.aquames.module.equipment.mapper.MaintenanceRecordMapper;
import com.aquames.module.equipment.mapper.RepairOrderMapper;
import com.aquames.module.equipment.service.MaintenanceService;
import com.aquames.module.equipment.vo.FaultVO;
import com.aquames.module.equipment.vo.MaintenancePlanVO;
import com.aquames.module.equipment.vo.MaintenanceRecordVO;
import com.aquames.module.equipment.vo.RepairOrderVO;
import com.aquames.module.system.entity.SysUser;
import com.aquames.module.system.mapper.SysUserMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 设备保养与故障维修服务实现。
 * <p>
 * 业务口径：
 * 1. 保养计划状态 0 停用 / 1 启用 / 2 已到期；启用且 next_date &lt;= 今天时由系统标记为 2 已到期；
 * 2. 有上次保养日期时，下次保养日期 = 上次保养日期 + 周期；无上次保养日期时，下次保养日期为首次计划日期（缺省为今天 + 周期）；
 * 3. 执行保养写入保养记录，回写 last_date = 保养日期、next_date = 保养日期 + 周期，计划恢复为启用（若仍到期则为已到期）；
 * 4. 故障单状态 0 待派工 → 1 已派工 → 2 维修中 → 3 已完工 → 4 已关闭；派工单状态 0 已派工 → 1 维修中 → 2 已完工 → 3 已关闭；
 * 5. 派工时设备状态置 1 维修中，完工提交维修报告后设备恢复 0 正常；同一设备同时只允许一张处理中（0/1/2）故障单；
 * 6. 改派仅允许在故障单 1 已派工且原派工单 0 已派工（未开工）时进行：关闭原派工单并记录改派原因，新建派工单给新维修人；
 * 7. 同一故障单同时至多一张未关闭派工单（status in 0/1/2），由 Service 在锁定故障单后校验。
 */
@Service
public class MaintenanceServiceImpl implements MaintenanceService {

    private static final DateTimeFormatter NO_DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final Set<String> MAINTENANCE_RESULTS = new HashSet<>(
            Arrays.asList("合格", "不合格", "需复检"));

    private final MaintenancePlanMapper planMapper;
    private final MaintenanceRecordMapper recordMapper;
    private final FaultReportMapper faultMapper;
    private final RepairOrderMapper repairMapper;
    private final EquipmentMapper equipmentMapper;
    private final EmployeeMapper employeeMapper;
    private final SysUserMapper sysUserMapper;

    public MaintenanceServiceImpl(MaintenancePlanMapper planMapper, MaintenanceRecordMapper recordMapper,
                                  FaultReportMapper faultMapper, RepairOrderMapper repairMapper,
                                  EquipmentMapper equipmentMapper, EmployeeMapper employeeMapper,
                                  SysUserMapper sysUserMapper) {
        this.planMapper = planMapper;
        this.recordMapper = recordMapper;
        this.faultMapper = faultMapper;
        this.repairMapper = repairMapper;
        this.equipmentMapper = equipmentMapper;
        this.employeeMapper = employeeMapper;
        this.sysUserMapper = sysUserMapper;
    }

    /* ==================== 保养计划与保养记录 ==================== */

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PageResult<MaintenancePlanVO> pagePlans(PlanQueryDTO query) {
        syncDuePlans();
        query.setPlanName(trimToNull(query.getPlanName()));
        query.setEquipmentKeyword(trimToNull(query.getEquipmentKeyword()));
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<MaintenancePlanVO> list = planMapper.selectPlanList(query);
        PageInfo<MaintenancePlanVO> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MaintenancePlanVO getPlan(Long planId) {
        syncDuePlans();
        MaintenancePlanVO vo = planMapper.selectPlanVoById(planId);
        if (vo == null) {
            throw new BusinessException("保养计划不存在");
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void savePlan(PlanSaveDTO dto) {
        boolean edit = dto.getPlanId() != null;
        MaintenancePlan existing = null;
        if (edit) {
            existing = planMapper.selectByIdForUpdate(dto.getPlanId());
            if (existing == null) {
                throw new BusinessException("保养计划不存在");
            }
        }
        if (dto.getEquipmentId() == null) {
            throw new BusinessException("设备不能为空");
        }
        EqmEquipment equipment = equipmentMapper.selectById(dto.getEquipmentId());
        if (equipment == null) {
            throw new BusinessException("设备不存在");
        }
        if (isDisabledOrScrapped(equipment.getStatus())) {
            throw new BusinessException("设备已停用或报废，不能制定保养计划");
        }
        if (dto.getOwnerId() != null) {
            validateEmployee(dto.getOwnerId(), "负责人");
        }
        String planName = requireText(dto.getPlanName(), "计划名称", 100);
        String content = dto.getContent() == null ? null : dto.getContent().trim();
        if (content != null && content.length() > 500) {
            throw new BusinessException("保养内容不能超过 500 个字符");
        }
        if (content != null && content.isEmpty()) {
            content = null;
        }
        String remark = trimToNull(dto.getRemark());
        if (remark != null && remark.length() > 500) {
            throw new BusinessException("备注不能超过 500 个字符");
        }
        Integer cycleDays = dto.getCycleDays();
        if (cycleDays == null || cycleDays <= 0) {
            throw new BusinessException("保养周期必须大于 0 天");
        }
        if (cycleDays > 3650) {
            throw new BusinessException("保养周期不能超过 3650 天");
        }

        LocalDate today = LocalDate.now();
        LocalDate lastDate = dto.getLastDate();
        LocalDate nextDate = dto.getNextDate();
        if (lastDate != null) {
            if (lastDate.isAfter(today)) {
                throw new BusinessException("上次保养日期不能晚于当前日期");
            }
            LocalDate expected = lastDate.plusDays(cycleDays);
            if (nextDate == null) {
                nextDate = expected;
            } else if (!nextDate.equals(expected)) {
                throw new BusinessException("下次保养日期必须等于上次保养日期加保养周期（" + expected + "）");
            }
        } else {
            LocalDate expected = today.plusDays(cycleDays);
            if (nextDate == null) {
                nextDate = expected;
            } else if (!nextDate.equals(expected)) {
                throw new BusinessException("未填写上次保养日期时，下次保养日期必须为今天加保养周期（" + expected + "）");
            }
        }

        Integer reqStatus = dto.getStatus();
        if (reqStatus != null && reqStatus != Constants.PLAN_STATUS_DISABLED
                && reqStatus != Constants.PLAN_STATUS_ENABLED) {
            throw new BusinessException("计划状态只能为停用(0)或启用(1)");
        }
        int baseStatus;
        if (reqStatus != null) {
            baseStatus = reqStatus;
        } else if (existing != null) {
            baseStatus = Integer.valueOf(Constants.PLAN_STATUS_DISABLED).equals(existing.getStatus())
                    ? Constants.PLAN_STATUS_DISABLED : Constants.PLAN_STATUS_ENABLED;
        } else {
            baseStatus = Constants.PLAN_STATUS_ENABLED;
        }
        int status;
        if (baseStatus == Constants.PLAN_STATUS_DISABLED) {
            status = Constants.PLAN_STATUS_DISABLED;
        } else {
            status = nextDate.isAfter(today) ? Constants.PLAN_STATUS_ENABLED : Constants.PLAN_STATUS_DUE;
        }

        LocalDateTime now = nowSeconds();
        String operator = SecurityUtils.getCurrentUsername();
        MaintenancePlan plan = new MaintenancePlan();
        plan.setPlanId(existing == null ? null : existing.getPlanId());
        plan.setEquipmentId(dto.getEquipmentId());
        plan.setPlanName(planName);
        plan.setContent(content);
        plan.setCycleDays(cycleDays);
        plan.setLastDate(lastDate);
        plan.setNextDate(nextDate);
        plan.setOwnerId(dto.getOwnerId());
        plan.setStatus(status);
        plan.setRemark(remark);
        plan.setUpdateBy(operator);
        plan.setUpdateTime(now);
        if (existing == null) {
            plan.setCreateBy(operator);
            plan.setCreateTime(now);
            planMapper.insert(plan);
        } else {
            planMapper.update(plan);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePlan(Long planId) {
        if (planId == null) {
            throw new BusinessException("保养计划不能为空");
        }
        MaintenancePlan existing = planMapper.selectByIdForUpdate(planId);
        if (existing == null) {
            throw new BusinessException("保养计划不存在");
        }
        if (planMapper.countRecordsByPlanId(planId) > 0) {
            throw new BusinessException("该保养计划已有保养记录，不能删除");
        }
        planMapper.deleteById(planId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void executePlan(PlanExecuteDTO dto) {
        if (dto.getPlanId() == null) {
            throw new BusinessException("保养计划不能为空");
        }
        MaintenancePlan plan = planMapper.selectByIdForUpdate(dto.getPlanId());
        if (plan == null) {
            throw new BusinessException("保养计划不存在");
        }
        if (Integer.valueOf(Constants.PLAN_STATUS_DISABLED).equals(plan.getStatus())) {
            throw new BusinessException("保养计划已停用，不能执行保养");
        }
        EqmEquipment equipment = equipmentMapper.selectByIdForUpdate(plan.getEquipmentId());
        if (equipment == null) {
            throw new BusinessException("设备不存在");
        }
        if (isDisabledOrScrapped(equipment.getStatus())) {
            throw new BusinessException("设备已停用或报废，不能执行保养");
        }
        if (Integer.valueOf(Constants.EQUIP_STATUS_REPAIRING).equals(equipment.getStatus())) {
            throw new BusinessException("设备正在维修中，不能执行保养");
        }
        Long executorId = resolveEmployeeId(dto.getExecutorId(), "执行人", true);
        LocalDate today = LocalDate.now();
        LocalDate doneDate = dto.getDoneDate() == null ? today : dto.getDoneDate();
        if (doneDate.isAfter(today)) {
            throw new BusinessException("保养日期不能晚于当前日期");
        }
        String result = requireText(dto.getResult(), "保养结果", 50);
        if (!MAINTENANCE_RESULTS.contains(result)) {
            throw new BusinessException("保养结果只能为合格、不合格或需复检");
        }
        BigDecimal cost = dto.getCost();
        if (cost != null) {
            if (cost.compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException("保养费用不能为负数");
            }
            cost = cost.setScale(2, RoundingMode.HALF_UP);
            if (cost.compareTo(new BigDecimal("99999999.99")) > 0) {
                throw new BusinessException("保养费用最多 8 位整数、2 位小数");
            }
        }
        String remark = trimToNull(dto.getRemark());
        if (remark != null && remark.length() > 500) {
            throw new BusinessException("备注不能超过 500 个字符");
        }

        if (recordMapper.countByPlanAndDate(plan.getPlanId(), doneDate) > 0) {
            throw new BusinessException(409, "该保养计划在 " + doneDate + " 已有保养记录，不能重复执行");
        }
        // 补录规则：保养日期早于当前计划周期起点时，仅补录历史记录，不回写当前计划排程，避免覆盖未到期计划
        LocalDate cycleStart = plan.getLastDate();
        if (cycleStart == null && plan.getNextDate() != null && plan.getCycleDays() != null) {
            cycleStart = plan.getNextDate().minusDays(plan.getCycleDays());
        }
        boolean backfill = cycleStart != null && doneDate.isBefore(cycleStart);

        LocalDateTime now = nowSeconds();
        String operator = SecurityUtils.getCurrentUsername();
        MaintenanceRecord record = new MaintenanceRecord();
        record.setPlanId(plan.getPlanId());
        record.setEquipmentId(plan.getEquipmentId());
        record.setDoneDate(doneDate);
        record.setExecutorId(executorId);
        record.setResult(result);
        record.setCost(cost);
        record.setRemark(remark);
        record.setCreateBy(operator);
        record.setCreateTime(now);
        record.setUpdateBy(operator);
        record.setUpdateTime(now);
        recordMapper.insert(record);

        if (!backfill) {
            LocalDate nextDate = doneDate.plusDays(plan.getCycleDays());
            int status = nextDate.isAfter(today) ? Constants.PLAN_STATUS_ENABLED : Constants.PLAN_STATUS_DUE;
            planMapper.updateAfterExecute(plan.getPlanId(), doneDate, nextDate, status, operator, now);
        }
    }

    @Override
    public PageResult<MaintenanceRecordVO> pageRecords(RecordQueryDTO query) {
        query.setEquipmentKeyword(trimToNull(query.getEquipmentKeyword()));
        query.setPlanName(trimToNull(query.getPlanName()));
        query.setExecutorName(trimToNull(query.getExecutorName()));
        query.setResult(trimToNull(query.getResult()));
        query.setStartDate(normalizeDate(query.getStartDate(), "开始日期"));
        query.setEndDate(normalizeDate(query.getEndDate(), "结束日期"));
        checkDateRange(query.getStartDate(), query.getEndDate());
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<MaintenanceRecordVO> list = recordMapper.selectRecordList(query);
        PageInfo<MaintenanceRecordVO> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    /* ==================== 故障上报与派工维修 ==================== */

    @Override
    public PageResult<FaultVO> pageFaults(FaultQueryDTO query) {
        query.setFaultNo(trimToNull(query.getFaultNo()));
        query.setEquipmentKeyword(trimToNull(query.getEquipmentKeyword()));
        query.setStartDate(normalizeDate(query.getStartDate(), "开始日期"));
        query.setEndDate(normalizeDate(query.getEndDate(), "结束日期"));
        checkDateRange(query.getStartDate(), query.getEndDate());
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<FaultVO> list = faultMapper.selectFaultList(query);
        PageInfo<FaultVO> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    public FaultVO getFault(Long faultId) {
        FaultVO vo = faultMapper.selectFaultVoById(faultId);
        if (vo == null) {
            throw new BusinessException("故障单不存在");
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reportFault(FaultSaveDTO dto) {
        if (dto.getEquipmentId() == null) {
            throw new BusinessException("故障设备不能为空");
        }
        EqmEquipment equipment = equipmentMapper.selectByIdForUpdate(dto.getEquipmentId());
        if (equipment == null) {
            throw new BusinessException("设备不存在");
        }
        if (isDisabledOrScrapped(equipment.getStatus())) {
            throw new BusinessException("设备已停用或报废，不能上报故障");
        }
        if (faultMapper.countActiveByEquipment(equipment.getEquipmentId()) > 0) {
            throw new BusinessException("该设备存在处理中的故障单，不能重复上报");
        }
        Long reporterId = resolveEmployeeId(dto.getReporterId(), "上报人", true);
        String faultDesc = requireText(dto.getFaultDesc(), "故障描述", 500);
        Integer severity = dto.getSeverity();
        if (severity == null || severity < 1 || severity > 3) {
            throw new BusinessException("紧急程度只能为一般(1)、重要(2)或紧急(3)");
        }
        String remark = trimToNull(dto.getRemark());
        if (remark != null && remark.length() > 500) {
            throw new BusinessException("备注不能超过 500 个字符");
        }
        LocalDateTime now = nowSeconds();
        LocalDateTime reportTime = parseTime(dto.getReportTime(), now, "上报时间");
        if (reportTime.isAfter(now.plusMinutes(5))) {
            throw new BusinessException("上报时间不能晚于当前时间");
        }
        String operator = SecurityUtils.getCurrentUsername();
        FaultReport report = new FaultReport();
        report.setFaultNo(nextFaultNo(now.toLocalDate()));
        report.setEquipmentId(equipment.getEquipmentId());
        report.setFaultDesc(faultDesc);
        report.setSeverity(severity);
        report.setReporterId(reporterId);
        report.setReportTime(reportTime);
        report.setStatus(Constants.FAULT_STATUS_PENDING);
        report.setRemark(remark);
        report.setCreateBy(operator);
        report.setCreateTime(now);
        report.setUpdateBy(operator);
        report.setUpdateTime(now);
        faultMapper.insert(report);
    }

    @Override
    public PageResult<RepairOrderVO> pageRepairs(RepairQueryDTO query) {
        query.setRepairNo(trimToNull(query.getRepairNo()));
        query.setFaultNo(trimToNull(query.getFaultNo()));
        query.setEquipmentKeyword(trimToNull(query.getEquipmentKeyword()));
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<RepairOrderVO> list = repairMapper.selectRepairList(query);
        PageInfo<RepairOrderVO> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    public RepairOrderVO getRepair(Long repairId) {
        RepairOrderVO vo = repairMapper.selectRepairVoById(repairId);
        if (vo == null) {
            throw new BusinessException("派工维修单不存在");
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void dispatch(Long faultId, Long repairerId, String reassignReason) {
        if (faultId == null) {
            throw new BusinessException("故障单不能为空");
        }
        if (repairerId == null) {
            throw new BusinessException("维修人不能为空");
        }
        FaultReport fault = faultMapper.selectByIdForUpdate(faultId);
        if (fault == null) {
            throw new BusinessException("故障单不存在");
        }
        Integer status = fault.getStatus();
        if (Integer.valueOf(Constants.FAULT_STATUS_CLOSED).equals(status)) {
            throw new BusinessException("故障单已关闭，不能重复派工");
        }
        if (Integer.valueOf(Constants.FAULT_STATUS_FINISHED).equals(status)) {
            throw new BusinessException("故障单已完工，不能重复派工");
        }
        if (Integer.valueOf(Constants.FAULT_STATUS_REPAIRING).equals(status)) {
            throw new BusinessException("故障单维修中，不能派工或改派");
        }
        if (!Integer.valueOf(Constants.FAULT_STATUS_PENDING).equals(status)
                && !Integer.valueOf(Constants.FAULT_STATUS_DISPATCHED).equals(status)) {
            throw new BusinessException("故障单状态非法，不能派工");
        }
        EqmEquipment equipment = equipmentMapper.selectByIdForUpdate(fault.getEquipmentId());
        if (equipment == null) {
            throw new BusinessException("设备不存在");
        }
        if (Integer.valueOf(Constants.EQUIP_STATUS_DISABLED).equals(equipment.getStatus())) {
            throw new BusinessException("设备已停用，不能派工");
        }
        if (Integer.valueOf(Constants.EQUIP_STATUS_SCRAPPED).equals(equipment.getStatus())) {
            throw new BusinessException("设备已报废，不能派工");
        }
        validateRepairer(repairerId);
        LoginUser loginUser = SecurityUtils.getLoginUser();
        Long dispatchBy = loginUser == null ? null : loginUser.getUserId();
        if (dispatchBy == null) {
            throw new BusinessException("无法获取当前派工人账号，请重新登录");
        }
        LocalDateTime now = nowSeconds();
        String operator = SecurityUtils.getCurrentUsername();
        if (fault.getReportTime() != null && now.isBefore(fault.getReportTime())) {
            throw new BusinessException("派工时间不能早于故障上报时间");
        }
        if (Integer.valueOf(Constants.FAULT_STATUS_PENDING).equals(status)) {
            RepairOrder active = repairMapper.selectActiveByFaultIdForUpdate(faultId);
            if (active != null) {
                throw new BusinessException("该故障单已有未关闭的派工单，不能重复派工");
            }
            createRepairOrder(faultId, repairerId, dispatchBy, now, null, operator);
            faultMapper.updateStatus(faultId, Constants.FAULT_STATUS_DISPATCHED, operator, now);
            equipmentMapper.updateStatus(equipment.getEquipmentId(), Constants.EQUIP_STATUS_REPAIRING, operator, now);
        } else {
            String reason = requireText(reassignReason, "改派原因", 300);
            RepairOrder active = repairMapper.selectActiveByFaultIdForUpdate(faultId);
            if (active == null) {
                throw new BusinessException("当前故障单没有可改派的派工单");
            }
            if (!Integer.valueOf(Constants.REPAIR_STATUS_DISPATCHED).equals(active.getStatus())) {
                throw new BusinessException("原派工单已开工或已结束，不能改派");
            }
            if (repairerId.equals(active.getRepairerId())) {
                throw new BusinessException("新维修人不能与原维修人相同");
            }
            repairMapper.updateCloseForReassign(active.getRepairId(), "改派关闭：" + reason, operator, now);
            createRepairOrder(faultId, repairerId, dispatchBy, now,
                    "改派自 " + active.getRepairNo(), operator);
            faultMapper.updateStatus(faultId, Constants.FAULT_STATUS_DISPATCHED, operator, now);
            equipmentMapper.updateStatus(equipment.getEquipmentId(), Constants.EQUIP_STATUS_REPAIRING, operator, now);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startRepair(Long repairId) {
        if (repairId == null) {
            throw new BusinessException("派工单不能为空");
        }
        RepairOrder snapshot = repairMapper.selectById(repairId);
        if (snapshot == null) {
            throw new BusinessException("派工单不存在");
        }
        FaultReport fault = faultMapper.selectByIdForUpdate(snapshot.getFaultId());
        if (fault == null) {
            throw new BusinessException("故障单不存在");
        }
        RepairOrder order = repairMapper.selectByIdForUpdate(repairId);
        if (order == null) {
            throw new BusinessException("派工单不存在");
        }
        if (Integer.valueOf(Constants.REPAIR_STATUS_REPAIRING).equals(order.getStatus())) {
            throw new BusinessException("该派工单已开工，不能重复开工");
        }
        if (Integer.valueOf(Constants.REPAIR_STATUS_FINISHED).equals(order.getStatus())) {
            throw new BusinessException("该派工单已完工，不能重复开工");
        }
        if (Integer.valueOf(Constants.REPAIR_STATUS_CLOSED).equals(order.getStatus())) {
            throw new BusinessException("该派工单已关闭，不能开工");
        }
        if (!Integer.valueOf(Constants.REPAIR_STATUS_DISPATCHED).equals(order.getStatus())) {
            throw new BusinessException("派工单状态非法，不能开工");
        }
        if (!Integer.valueOf(Constants.FAULT_STATUS_DISPATCHED).equals(fault.getStatus())) {
            throw new BusinessException("故障单状态不是已派工，不能开工");
        }
        LocalDateTime now = nowSeconds();
        if (order.getDispatchTime() != null && now.isBefore(order.getDispatchTime())) {
            throw new BusinessException("开工时间不能早于派工时间");
        }
        if (fault.getReportTime() != null && now.isBefore(fault.getReportTime())) {
            throw new BusinessException("开工时间不能早于故障上报时间");
        }
        String operator = SecurityUtils.getCurrentUsername();
        repairMapper.updateStart(repairId, now, operator, now);
        faultMapper.updateStatus(fault.getFaultId(), Constants.FAULT_STATUS_REPAIRING, operator, now);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void finishRepair(RepairFinishDTO dto) {
        if (dto.getRepairId() == null) {
            throw new BusinessException("派工单不能为空");
        }
        RepairOrder snapshot = repairMapper.selectById(dto.getRepairId());
        if (snapshot == null) {
            throw new BusinessException("派工单不存在");
        }
        FaultReport fault = faultMapper.selectByIdForUpdate(snapshot.getFaultId());
        if (fault == null) {
            throw new BusinessException("故障单不存在");
        }
        RepairOrder order = repairMapper.selectByIdForUpdate(dto.getRepairId());
        if (order == null) {
            throw new BusinessException("派工单不存在");
        }
        if (Integer.valueOf(Constants.REPAIR_STATUS_DISPATCHED).equals(order.getStatus())) {
            throw new BusinessException("维修尚未开工，不能完工");
        }
        if (Integer.valueOf(Constants.REPAIR_STATUS_FINISHED).equals(order.getStatus())) {
            throw new BusinessException("该派工单已完工，不能重复完工");
        }
        if (Integer.valueOf(Constants.REPAIR_STATUS_CLOSED).equals(order.getStatus())) {
            throw new BusinessException("该派工单已关闭，不能完工");
        }
        if (!Integer.valueOf(Constants.REPAIR_STATUS_REPAIRING).equals(order.getStatus())) {
            throw new BusinessException("派工单状态非法，不能完工");
        }
        if (!Integer.valueOf(Constants.FAULT_STATUS_REPAIRING).equals(fault.getStatus())) {
            throw new BusinessException("故障单状态不是维修中，不能完工");
        }
        String measure = trimToNull(dto.getRepairMeasure());
        if (measure == null) {
            throw new BusinessException("维修报告未填写维修措施时不能完工");
        }
        if (measure.length() > 500) {
            throw new BusinessException("维修措施不能超过 500 个字符");
        }
        String repairResult = trimToNull(dto.getRepairResult());
        if (repairResult == null) {
            throw new BusinessException("维修报告未填写处理结果时不能完工");
        }
        if (repairResult.length() > 100) {
            throw new BusinessException("维修结果不能超过 100 个字符");
        }
        String replacedParts = trimToNull(dto.getReplacedParts());
        if (replacedParts != null && replacedParts.length() > 200) {
            throw new BusinessException("更换备件不能超过 200 个字符");
        }
        BigDecimal workHours = dto.getWorkHours();
        if (workHours != null) {
            if (workHours.compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException("维修工时不能为负数");
            }
            workHours = workHours.setScale(2, RoundingMode.HALF_UP);
            if (workHours.compareTo(new BigDecimal("9999.99")) > 0) {
                throw new BusinessException("维修工时最多 4 位整数、2 位小数");
            }
        }
        String remark;
        if (dto.getRemark() == null) {
            remark = order.getRemark();
        } else {
            remark = trimToNull(dto.getRemark());
            if (remark != null && remark.length() > 500) {
                throw new BusinessException("备注不能超过 500 个字符");
            }
        }
        LocalDateTime now = nowSeconds();
        if (order.getStartTime() != null && now.isBefore(order.getStartTime())) {
            throw new BusinessException("完工时间不能早于开工时间");
        }
        String operator = SecurityUtils.getCurrentUsername();
        repairMapper.updateFinish(order.getRepairId(), now, measure, replacedParts, workHours,
                repairResult, remark, operator, now);
        faultMapper.updateStatus(fault.getFaultId(), Constants.FAULT_STATUS_FINISHED, operator, now);
        EqmEquipment equipment = equipmentMapper.selectByIdForUpdate(fault.getEquipmentId());
        if (equipment != null && Integer.valueOf(Constants.EQUIP_STATUS_REPAIRING).equals(equipment.getStatus())) {
            equipmentMapper.updateStatus(equipment.getEquipmentId(), Constants.EQUIP_STATUS_NORMAL, operator, now);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeFault(Long faultId) {
        if (faultId == null) {
            throw new BusinessException("故障单不能为空");
        }
        FaultReport fault = faultMapper.selectByIdForUpdate(faultId);
        if (fault == null) {
            throw new BusinessException("故障单不存在");
        }
        if (Integer.valueOf(Constants.FAULT_STATUS_CLOSED).equals(fault.getStatus())) {
            throw new BusinessException("故障单已关闭，不能重复关闭");
        }
        if (!Integer.valueOf(Constants.FAULT_STATUS_FINISHED).equals(fault.getStatus())) {
            throw new BusinessException("仅已完工的故障单可以关闭归档");
        }
        RepairOrder active = repairMapper.selectActiveByFaultIdForUpdate(faultId);
        if (active == null || !Integer.valueOf(Constants.REPAIR_STATUS_FINISHED).equals(active.getStatus())) {
            throw new BusinessException("未找到已完工的派工维修单，不能关闭故障单");
        }
        LocalDateTime now = nowSeconds();
        String operator = SecurityUtils.getCurrentUsername();
        repairMapper.updateClose(active.getRepairId(), operator, now);
        faultMapper.updateStatus(faultId, Constants.FAULT_STATUS_CLOSED, operator, now);
    }

    /* ==================== 下拉选项 ==================== */

    @Override
    public BasEmployee currentEmployee() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null || loginUser.getUserName() == null) {
            return null;
        }
        SysUser user = sysUserMapper.selectByUserName(loginUser.getUserName());
        if (user == null || user.getEmpNo() == null || user.getEmpNo().trim().isEmpty()) {
            return null;
        }
        BasEmployee employee = employeeMapper.selectByEmpNo(user.getEmpNo().trim());
        if (employee == null || !Integer.valueOf(Constants.EMP_ON_JOB).equals(employee.getStatus())) {
            return null;
        }
        return employee;
    }

    @Override
    public List<BasEmployee> repairerOptions() {
        return equipmentMapper.selectRepairerOptions();
    }

    @Override
    public List<FaultVO> pendingFaults() {
        return faultMapper.selectPendingFaults();
    }

    /* ==================== 内部校验与工具 ==================== */

    private void syncDuePlans() {
        planMapper.markDuePlans("system", nowSeconds());
    }

    private boolean isDisabledOrScrapped(Integer status) {
        return Integer.valueOf(Constants.EQUIP_STATUS_DISABLED).equals(status)
                || Integer.valueOf(Constants.EQUIP_STATUS_SCRAPPED).equals(status);
    }

    private void validateRepairer(Long repairerId) {
        if (repairerId == null) {
            throw new BusinessException("维修人不能为空");
        }
        BasEmployee repairer = employeeMapper.selectByEmpId(repairerId);
        if (repairer == null) {
            throw new BusinessException("维修人不存在");
        }
        if (!Integer.valueOf(Constants.EMP_ON_JOB).equals(repairer.getStatus())) {
            throw new BusinessException("维修人「" + repairer.getEmpName() + "」已离职，不能派工");
        }
        List<BasEmployee> options = equipmentMapper.selectRepairerOptions();
        boolean matched = false;
        for (BasEmployee e : options) {
            if (repairerId.equals(e.getEmpId())) {
                matched = true;
                break;
            }
        }
        if (!matched) {
            throw new BusinessException("所选人员未绑定启用账号、已离职或不存在，不能派工");
        }
    }

    private void createRepairOrder(Long faultId, Long repairerId, Long dispatchBy, LocalDateTime now,
                                   String remark, String operator) {
        RepairOrder order = new RepairOrder();
        order.setRepairNo(nextRepairNo(now.toLocalDate()));
        order.setFaultId(faultId);
        order.setRepairerId(repairerId);
        order.setDispatchBy(dispatchBy);
        order.setDispatchTime(now);
        order.setStatus(Constants.REPAIR_STATUS_DISPATCHED);
        order.setRemark(remark);
        order.setCreateBy(operator);
        order.setCreateTime(now);
        order.setUpdateBy(operator);
        order.setUpdateTime(now);
        repairMapper.insert(order);
    }

    private BasEmployee validateEmployee(Long empId, String label) {
        if (empId == null) {
            throw new BusinessException(label + "不能为空");
        }
        BasEmployee employee = employeeMapper.selectByEmpId(empId);
        if (employee == null) {
            throw new BusinessException(label + "不存在");
        }
        if (!Integer.valueOf(Constants.EMP_ON_JOB).equals(employee.getStatus())) {
            throw new BusinessException(label + "「" + employee.getEmpName() + "」已离职，不能关联");
        }
        return employee;
    }

    private Long resolveEmployeeId(Long explicitId, String label, boolean required) {
        if (explicitId != null) {
            return validateEmployee(explicitId, label).getEmpId();
        }
        String username = SecurityUtils.getCurrentUsername();
        if (username != null && !"system".equals(username)) {
            SysUser user = sysUserMapper.selectByUserName(username);
            if (user != null && user.getEmpNo() != null && !user.getEmpNo().trim().isEmpty()) {
                BasEmployee employee = employeeMapper.selectByEmpNo(user.getEmpNo().trim());
                if (employee != null) {
                    if (!Integer.valueOf(Constants.EMP_ON_JOB).equals(employee.getStatus())) {
                        if (required) {
                            throw new BusinessException(label + "「" + employee.getEmpName() + "」已离职，请重新选择");
                        }
                        return null;
                    }
                    return employee.getEmpId();
                }
            }
        }
        if (required) {
            throw new BusinessException(label + "不能为空（当前账号未绑定在职员工，请手动选择）");
        }
        return null;
    }

    private String nextFaultNo(LocalDate date) {
        String prefix = "FR" + NO_DATE_FMT.format(date);
        String max = faultMapper.selectMaxFaultNoByPrefix(prefix);
        int seq = 1;
        if (max != null && max.length() > prefix.length()) {
            String tail = max.substring(prefix.length());
            try {
                seq = Integer.parseInt(tail) + 1;
            } catch (NumberFormatException ignored) {
                seq = 1;
            }
        }
        return prefix + String.format("%03d", seq);
    }

    private String nextRepairNo(LocalDate date) {
        String prefix = "RP" + NO_DATE_FMT.format(date);
        String max = repairMapper.selectMaxRepairNoByPrefix(prefix);
        int seq = 1;
        if (max != null && max.length() > prefix.length()) {
            String tail = max.substring(prefix.length());
            try {
                seq = Integer.parseInt(tail) + 1;
            } catch (NumberFormatException ignored) {
                seq = 1;
            }
        }
        return prefix + String.format("%03d", seq);
    }

    private LocalDateTime parseTime(String text, LocalDateTime fallback, String label) {
        if (text == null || text.trim().isEmpty()) {
            return fallback;
        }
        String s = text.trim().replace('T', ' ');
        if (s.length() == 10) {
            s = s + " 00:00:00";
        } else if (s.length() == 16) {
            s = s + ":00";
        } else if (s.length() > 19) {
            s = s.substring(0, 19);
        }
        try {
            return DateUtils.parseDateTime(s);
        } catch (DateTimeParseException e) {
            throw new BusinessException(label + "格式不正确，应为 yyyy-MM-dd HH:mm");
        }
    }

    private String normalizeDate(String text, String label) {
        String s = trimToNull(text);
        if (s == null) {
            return null;
        }
        try {
            DateUtils.parseDate(s);
            return s;
        } catch (DateTimeParseException e) {
            throw new BusinessException(label + "格式不正确，应为 yyyy-MM-dd");
        }
    }

    private void checkDateRange(String startDate, String endDate) {
        if (startDate != null && endDate != null && startDate.compareTo(endDate) > 0) {
            throw new BusinessException("开始日期不能晚于结束日期");
        }
    }

    private String requireText(String value, String label, int maxLength) {
        String s = trimToNull(value);
        if (s == null) {
            throw new BusinessException(label + "不能为空");
        }
        if (s.length() > maxLength) {
            throw new BusinessException(label + "不能超过 " + maxLength + " 个字符");
        }
        return s;
    }

    private static LocalDateTime nowSeconds() {
        return LocalDateTime.now().withNano(0);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String s = value.trim();
        return s.isEmpty() ? null : s;
    }
}
