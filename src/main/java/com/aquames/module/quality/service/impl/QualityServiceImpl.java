package com.aquames.module.quality.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.Constants;
import com.aquames.common.DateUtils;
import com.aquames.common.PageResult;
import com.aquames.framework.security.LoginUser;
import com.aquames.framework.security.SecurityUtils;
import com.aquames.module.base.entity.BasEmployee;
import com.aquames.module.base.entity.BasOrganization;
import com.aquames.module.base.mapper.EmployeeMapper;
import com.aquames.module.base.mapper.OrgMapper;
import com.aquames.module.production.entity.WorkOrder;
import com.aquames.module.production.mapper.WorkOrderMapper;
import com.aquames.module.production.mapper.WorkOrderProcessMapper;
import com.aquames.module.production.vo.WorkOrderProcessVO;
import com.aquames.module.production.vo.WorkOrderVO;
import com.aquames.module.quality.dto.AbnormalHandleDTO;
import com.aquames.module.quality.dto.AbnormalQueryDTO;
import com.aquames.module.quality.dto.AbnormalSaveDTO;
import com.aquames.module.quality.dto.DefectHandleDTO;
import com.aquames.module.quality.dto.DefectQueryDTO;
import com.aquames.module.quality.dto.DefectSaveDTO;
import com.aquames.module.quality.dto.ViolationHandleDTO;
import com.aquames.module.quality.dto.ViolationQueryDTO;
import com.aquames.module.quality.dto.ViolationSaveDTO;
import com.aquames.module.quality.entity.AbnormalProcess;
import com.aquames.module.quality.entity.DefectRecord;
import com.aquames.module.quality.entity.ViolationRecord;
import com.aquames.module.quality.mapper.AbnormalMapper;
import com.aquames.module.quality.mapper.DefectMapper;
import com.aquames.module.quality.mapper.ViolationMapper;
import com.aquames.module.quality.service.QualityService;
import com.aquames.module.quality.vo.AbnormalVO;
import com.aquames.module.quality.vo.DefectVO;
import com.aquames.module.quality.vo.ViolationVO;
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
import java.util.ArrayList;
import java.util.List;

/**
 * 质量管理服务实现。
 * <p>
 * 业务口径：
 * 1. 质量记录（残次品/违规/异常工序）仅可关联已发布(1)、生产中(2)、已完工(3)的工单；
 * 2. 残次品与异常工序的工序必须属于所选工单的工单工序；违规工站必须为启用的工站（org_type=5）；
 * 3. 残次品数量不得大于该工单+工序累计报工总片数（提示核对）；
 * 4. 残次品/违规记录仅待处理状态可删除，已处理或已报废记录保留追溯；
 * 5. 异常工序状态：0 待处理 → 1 处理中 → 2 已关闭（可 0→2 直接关闭），关闭必须填写处理结果且不可再修改。
 */
@Service
public class QualityServiceImpl implements QualityService {

    private static final DateTimeFormatter DEFECT_DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final DefectMapper defectMapper;
    private final ViolationMapper violationMapper;
    private final AbnormalMapper abnormalMapper;
    private final WorkOrderMapper workOrderMapper;
    private final WorkOrderProcessMapper workOrderProcessMapper;
    private final EmployeeMapper employeeMapper;
    private final OrgMapper orgMapper;
    private final SysUserMapper sysUserMapper;

    public QualityServiceImpl(DefectMapper defectMapper, ViolationMapper violationMapper,
                              AbnormalMapper abnormalMapper, WorkOrderMapper workOrderMapper,
                              WorkOrderProcessMapper workOrderProcessMapper, EmployeeMapper employeeMapper,
                              OrgMapper orgMapper, SysUserMapper sysUserMapper) {
        this.defectMapper = defectMapper;
        this.violationMapper = violationMapper;
        this.abnormalMapper = abnormalMapper;
        this.workOrderMapper = workOrderMapper;
        this.workOrderProcessMapper = workOrderProcessMapper;
        this.employeeMapper = employeeMapper;
        this.orgMapper = orgMapper;
        this.sysUserMapper = sysUserMapper;
    }

    /* ==================== 残次品 ==================== */

    @Override
    public PageResult<DefectVO> pageDefects(DefectQueryDTO query) {
        query.setDefectNo(trimToNull(query.getDefectNo()));
        query.setWoNo(trimToNull(query.getWoNo()));
        query.setProcessName(trimToNull(query.getProcessName()));
        query.setEmpName(trimToNull(query.getEmpName()));
        query.setDefectType(trimToNull(query.getDefectType()));
        query.setStartDate(normalizeDate(query.getStartDate(), "上报开始日期"));
        query.setEndDate(normalizeDate(query.getEndDate(), "上报结束日期"));
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<DefectVO> list = defectMapper.selectDefectList(query);
        PageInfo<DefectVO> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    public DefectVO getDefect(Long defectId) {
        DefectVO vo = defectMapper.selectDefectVoById(defectId);
        if (vo == null) {
            throw new BusinessException("残次品记录不存在");
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addDefect(DefectSaveDTO dto) {
        WorkOrder wo = validateWorkOrderForQuality(dto.getWoId());
        validateProcessBelongsToWorkOrder(wo.getWoId(), dto.getProcessId());
        validateEmployee(dto.getEmpId(), "责任员工");
        Long reporterId = resolveEmployeeId(dto.getReporterId(), "上报人", true);

        BigDecimal qty = dto.getDefectQty();
        if (qty == null || qty.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("残次品数量必须大于 0");
        }
        qty = qty.setScale(4, RoundingMode.HALF_UP);
        if (qty.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("残次品数量必须大于 0");
        }
        int reported = defectMapper.sumReportedPieces(wo.getWoId(), dto.getProcessId());
        if (qty.compareTo(BigDecimal.valueOf(reported)) > 0) {
            throw new BusinessException("残次品数量（" + qty.stripTrailingZeros().toPlainString()
                    + "）超过该工单工序累计报工总片数（" + reported + " 片），请核对");
        }

        String defectType = requireText(dto.getDefectType(), "缺陷类型", 50);
        String handleMethod = requireText(dto.getHandleMethod(), "处理方式", 100);
        String remark = trimToNull(dto.getRemark());
        if (remark != null && remark.length() > 500) {
            throw new BusinessException("备注不能超过 500 个字符");
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime reportTime = parseTime(dto.getReportTime(), now, "上报时间");
        String operator = SecurityUtils.getCurrentUsername();

        DefectRecord record = new DefectRecord();
        record.setDefectNo(nextDefectNo(now.toLocalDate()));
        record.setWoId(wo.getWoId());
        record.setProcessId(dto.getProcessId());
        record.setEmpId(dto.getEmpId());
        record.setDefectQty(qty);
        record.setDefectType(defectType);
        record.setHandleMethod(handleMethod);
        record.setHandleStatus(Constants.DEFECT_STATUS_PENDING);
        record.setReporterId(reporterId);
        record.setReportTime(reportTime);
        record.setRemark(remark);
        record.setCreateBy(operator);
        record.setCreateTime(now);
        record.setUpdateBy(operator);
        record.setUpdateTime(now);
        defectMapper.insert(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleDefect(DefectHandleDTO dto) {
        DefectRecord existing = defectMapper.selectByIdForUpdate(dto.getDefectId());
        if (existing == null) {
            throw new BusinessException("残次品记录不存在");
        }
        if (!Integer.valueOf(Constants.DEFECT_STATUS_PENDING).equals(existing.getHandleStatus())) {
            throw new BusinessException("该残次品记录已处理，不可重复处理");
        }
        int target = dto.getHandleStatus();
        if (target != Constants.DEFECT_STATUS_HANDLED && target != Constants.DEFECT_STATUS_SCRAPPED) {
            throw new BusinessException("处理状态只能为已处理(1)或已报废(2)");
        }
        String handleMethod = trimToNull(dto.getHandleMethod());
        if (handleMethod != null) {
            if (handleMethod.length() > 100) {
                throw new BusinessException("处理方式不能超过 100 个字符");
            }
            existing.setHandleMethod(handleMethod);
        }
        if (dto.getRemark() != null) {
            String remark = trimToNull(dto.getRemark());
            if (remark != null && remark.length() > 500) {
                throw new BusinessException("备注不能超过 500 个字符");
            }
            existing.setRemark(remark);
        }
        existing.setHandleStatus(target);
        existing.setUpdateBy(SecurityUtils.getCurrentUsername());
        existing.setUpdateTime(LocalDateTime.now());
        defectMapper.updateHandle(existing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDefect(Long defectId) {
        DefectRecord existing = defectMapper.selectByIdForUpdate(defectId);
        if (existing == null) {
            throw new BusinessException("残次品记录不存在");
        }
        if (!Integer.valueOf(Constants.DEFECT_STATUS_PENDING).equals(existing.getHandleStatus())) {
            throw new BusinessException("仅待处理状态的残次品记录可删除，已处理记录需保留追溯");
        }
        defectMapper.deleteById(defectId);
    }

    /* ==================== 违规记录 ==================== */

    @Override
    public PageResult<ViolationVO> pageViolations(ViolationQueryDTO query) {
        query.setWoNo(trimToNull(query.getWoNo()));
        query.setStationName(trimToNull(query.getStationName()));
        query.setEmpName(trimToNull(query.getEmpName()));
        query.setViolationType(trimToNull(query.getViolationType()));
        query.setStartDate(normalizeDate(query.getStartDate(), "违规开始日期"));
        query.setEndDate(normalizeDate(query.getEndDate(), "违规结束日期"));
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<ViolationVO> list = violationMapper.selectViolationList(query);
        PageInfo<ViolationVO> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    public ViolationVO getViolation(Long violationId) {
        ViolationVO vo = violationMapper.selectViolationVoById(violationId);
        if (vo == null) {
            throw new BusinessException("违规记录不存在");
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addViolation(ViolationSaveDTO dto) {
        WorkOrder wo = validateWorkOrderForQuality(dto.getWoId());
        validateStation(dto.getStationId());
        validateEmployee(dto.getEmpId(), "违规员工");
        Long recorderId = resolveEmployeeId(dto.getRecorderId(), "记录人", true);

        String violationType = requireText(dto.getViolationType(), "违规类型", 50);
        String violationDesc = trimToNull(dto.getViolationDesc());
        if (violationDesc != null && violationDesc.length() > 500) {
            throw new BusinessException("违规说明不能超过 500 个字符");
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime violationTime = parseTime(dto.getViolationTime(), now, "违规时间");
        String operator = SecurityUtils.getCurrentUsername();

        ViolationRecord record = new ViolationRecord();
        record.setWoId(wo.getWoId());
        record.setStationId(dto.getStationId());
        record.setEmpId(dto.getEmpId());
        record.setViolationType(violationType);
        record.setViolationDesc(violationDesc);
        record.setViolationTime(violationTime);
        record.setRecorderId(recorderId);
        record.setHandleResult(null);
        record.setStatus(Constants.VIOLATION_STATUS_PENDING);
        record.setCreateBy(operator);
        record.setCreateTime(now);
        record.setUpdateBy(operator);
        record.setUpdateTime(now);
        violationMapper.insert(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleViolation(ViolationHandleDTO dto) {
        ViolationRecord existing = violationMapper.selectByIdForUpdate(dto.getViolationId());
        if (existing == null) {
            throw new BusinessException("违规记录不存在");
        }
        if (!Integer.valueOf(Constants.VIOLATION_STATUS_PENDING).equals(existing.getStatus())) {
            throw new BusinessException("该违规记录已处理，不可重复处理");
        }
        String handleResult = requireText(dto.getHandleResult(), "处理结果", 200);
        violationMapper.updateHandle(existing.getViolationId(), handleResult,
                SecurityUtils.getCurrentUsername(), LocalDateTime.now());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteViolation(Long violationId) {
        ViolationRecord existing = violationMapper.selectByIdForUpdate(violationId);
        if (existing == null) {
            throw new BusinessException("违规记录不存在");
        }
        if (!Integer.valueOf(Constants.VIOLATION_STATUS_PENDING).equals(existing.getStatus())) {
            throw new BusinessException("仅待处理状态的违规记录可删除，已处理记录需保留追溯");
        }
        violationMapper.deleteById(violationId);
    }

    /* ==================== 异常工序 ==================== */

    @Override
    public PageResult<AbnormalVO> pageAbnormals(AbnormalQueryDTO query) {
        query.setWoNo(trimToNull(query.getWoNo()));
        query.setProcessName(trimToNull(query.getProcessName()));
        query.setAbnormalType(trimToNull(query.getAbnormalType()));
        query.setStartDate(normalizeDate(query.getStartDate(), "发现开始日期"));
        query.setEndDate(normalizeDate(query.getEndDate(), "发现结束日期"));
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<AbnormalVO> list = abnormalMapper.selectAbnormalList(query);
        PageInfo<AbnormalVO> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    public AbnormalVO getAbnormal(Long abnormalId) {
        AbnormalVO vo = abnormalMapper.selectAbnormalVoById(abnormalId);
        if (vo == null) {
            throw new BusinessException("异常工序记录不存在");
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addAbnormal(AbnormalSaveDTO dto) {
        WorkOrder wo = validateWorkOrderForQuality(dto.getWoId());
        validateProcessBelongsToWorkOrder(wo.getWoId(), dto.getProcessId());
        Long finderId = resolveEmployeeId(dto.getFinderId(), "发现人", true);

        String abnormalType = requireText(dto.getAbnormalType(), "异常类型", 50);
        String abnormalDesc = trimToNull(dto.getAbnormalDesc());
        if (abnormalDesc != null && abnormalDesc.length() > 500) {
            throw new BusinessException("异常描述不能超过 500 个字符");
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime findTime = parseTime(dto.getFindTime(), now, "发现时间");
        String operator = SecurityUtils.getCurrentUsername();

        AbnormalProcess record = new AbnormalProcess();
        record.setWoId(wo.getWoId());
        record.setProcessId(dto.getProcessId());
        record.setAbnormalType(abnormalType);
        record.setAbnormalDesc(abnormalDesc);
        record.setFindTime(findTime);
        record.setFinderId(finderId);
        record.setHandlerId(null);
        record.setHandleStatus(Constants.ABNORMAL_STATUS_PENDING);
        record.setHandleResult(null);
        record.setCloseTime(null);
        record.setCreateBy(operator);
        record.setCreateTime(now);
        record.setUpdateBy(operator);
        record.setUpdateTime(now);
        abnormalMapper.insert(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleAbnormal(AbnormalHandleDTO dto) {
        AbnormalProcess existing = abnormalMapper.selectByIdForUpdate(dto.getAbnormalId());
        if (existing == null) {
            throw new BusinessException("异常工序记录不存在");
        }
        if (Integer.valueOf(Constants.ABNORMAL_STATUS_CLOSED).equals(existing.getHandleStatus())) {
            throw new BusinessException("异常工序已关闭，不可再处理");
        }
        int target = dto.getHandleStatus();
        if (target != Constants.ABNORMAL_STATUS_HANDLING && target != Constants.ABNORMAL_STATUS_CLOSED) {
            throw new BusinessException("处理状态只能为处理中(1)或已关闭(2)");
        }

        Long handlerId = existing.getHandlerId();
        if (dto.getHandlerId() != null) {
            handlerId = validateEmployee(dto.getHandlerId(), "处理人").getEmpId();
        } else if (handlerId == null) {
            handlerId = resolveEmployeeId(null, "处理人", false);
        }

        String handleResult = existing.getHandleResult();
        if (dto.getHandleResult() != null) {
            handleResult = trimToNull(dto.getHandleResult());
            if (handleResult != null && handleResult.length() > 500) {
                throw new BusinessException("处理结果不能超过 500 个字符");
            }
        }
        LocalDateTime now = LocalDateTime.now();
        if (target == Constants.ABNORMAL_STATUS_CLOSED) {
            if (handleResult == null || handleResult.isEmpty()) {
                throw new BusinessException("关闭异常工序前必须填写处理结果");
            }
            existing.setCloseTime(now);
        } else {
            existing.setCloseTime(null);
        }
        existing.setHandlerId(handlerId);
        existing.setHandleStatus(target);
        existing.setHandleResult(handleResult);
        existing.setUpdateBy(SecurityUtils.getCurrentUsername());
        existing.setUpdateTime(now);
        abnormalMapper.updateHandle(existing);
    }

    /* ==================== 选项 ==================== */

    @Override
    public List<WorkOrderVO> workOrderOptions() {
        List<WorkOrderVO> all = workOrderMapper.selectOptions(false);
        List<WorkOrderVO> result = new ArrayList<>();
        if (all != null) {
            for (WorkOrderVO vo : all) {
                Integer status = vo.getWoStatus();
                if (Integer.valueOf(Constants.WO_STATUS_PUBLISHED).equals(status)
                        || Integer.valueOf(Constants.WO_STATUS_PRODUCING).equals(status)
                        || Integer.valueOf(Constants.WO_STATUS_FINISHED).equals(status)) {
                    result.add(vo);
                }
            }
        }
        return result;
    }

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

    /* ==================== 内部校验与工具 ==================== */

    private WorkOrder validateWorkOrderForQuality(Long woId) {
        if (woId == null) {
            throw new BusinessException("工单不能为空");
        }
        WorkOrder wo = workOrderMapper.selectById(woId);
        if (wo == null) {
            throw new BusinessException("工单不存在");
        }
        Integer status = wo.getWoStatus();
        if (!Integer.valueOf(Constants.WO_STATUS_PUBLISHED).equals(status)
                && !Integer.valueOf(Constants.WO_STATUS_PRODUCING).equals(status)
                && !Integer.valueOf(Constants.WO_STATUS_FINISHED).equals(status)) {
            throw new BusinessException("仅已发布、生产中或已完工的工单可登记质量记录");
        }
        return wo;
    }

    private void validateProcessBelongsToWorkOrder(Long woId, Long processId) {
        if (processId == null) {
            throw new BusinessException("工序不能为空");
        }
        List<WorkOrderProcessVO> processes = workOrderProcessMapper.selectByWoId(woId);
        boolean matched = false;
        if (processes != null) {
            for (WorkOrderProcessVO item : processes) {
                if (processId.equals(item.getProcessId())) {
                    matched = true;
                    break;
                }
            }
        }
        if (!matched) {
            throw new BusinessException("所选工序不属于该工单");
        }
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

    private void validateStation(Long stationId) {
        if (stationId == null) {
            throw new BusinessException("工站不能为空");
        }
        BasOrganization org = orgMapper.selectById(stationId);
        if (org == null) {
            throw new BusinessException("工站不存在");
        }
        if (!Integer.valueOf(Constants.ORG_TYPE_STATION).equals(org.getOrgType())) {
            throw new BusinessException("所选组织不是工站（组织类型须为工站）");
        }
        if (!Integer.valueOf(Constants.STATUS_NORMAL).equals(org.getStatus())) {
            throw new BusinessException("工站「" + org.getOrgName() + "」已停用，不能登记违规记录");
        }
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

    private String nextDefectNo(LocalDate date) {
        String prefix = "DF" + DEFECT_DATE_FMT.format(date);
        String max = defectMapper.selectMaxDefectNoByPrefix(prefix);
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

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String s = value.trim();
        return s.isEmpty() ? null : s;
    }
}
