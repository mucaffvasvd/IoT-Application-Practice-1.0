package com.aquames.module.production.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.framework.security.SecurityUtils;
import com.aquames.module.base.entity.BasEmployee;
import com.aquames.module.base.entity.BasOrganization;
import com.aquames.module.base.mapper.EmployeeMapper;
import com.aquames.module.base.mapper.OrgMapper;
import com.aquames.module.production.dto.AttendanceCheckInDTO;
import com.aquames.module.production.dto.AttendanceQueryDTO;
import com.aquames.module.production.entity.Attendance;
import com.aquames.module.production.entity.WorkOrder;
import com.aquames.module.production.mapper.AttendanceMapper;
import com.aquames.module.production.mapper.WorkOrderMapper;
import com.aquames.module.production.service.AttendanceService;
import com.aquames.module.production.vo.AttendanceVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 上岗记录服务实现：刷卡/选人上岗、异常卡登记、下岗结算工时。
 */
@Service
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceMapper attendanceMapper;
    private final EmployeeMapper employeeMapper;
    private final OrgMapper orgMapper;
    private final WorkOrderMapper workOrderMapper;

    public AttendanceServiceImpl(AttendanceMapper attendanceMapper, EmployeeMapper employeeMapper,
                                 OrgMapper orgMapper, WorkOrderMapper workOrderMapper) {
        this.attendanceMapper = attendanceMapper;
        this.employeeMapper = employeeMapper;
        this.orgMapper = orgMapper;
        this.workOrderMapper = workOrderMapper;
    }

    @Override
    public PageResult<AttendanceVO> page(AttendanceQueryDTO query) {
        query.setKeyword(trimToNull(query.getKeyword()));
        query.setStartDate(normalizeDate(query.getStartDate()));
        query.setEndDate(normalizeDate(query.getEndDate()));
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<AttendanceVO> list = attendanceMapper.selectAttendanceList(query);
        PageInfo<AttendanceVO> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    public AttendanceVO getById(Long attId) {
        AttendanceVO vo = attendanceMapper.selectAttendanceVoById(attId);
        if (vo == null) {
            throw new BusinessException("上岗记录不存在");
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkIn(AttendanceCheckInDTO dto) {
        BasOrganization station = orgMapper.selectById(dto.getStationId());
        if (station == null) {
            throw new BusinessException("工位不存在");
        }
        if (station.getOrgType() == null || station.getOrgType() != Constants.ORG_TYPE_WORKSTATION) {
            throw new BusinessException("上岗登记必须选择组织类型为「工位」的节点");
        }
        if (station.getStatus() != null && station.getStatus() != 0) {
            throw new BusinessException("工位「" + station.getOrgName() + "」已停用，不能上岗");
        }
        if (dto.getWoId() != null) {
            WorkOrder wo = workOrderMapper.selectById(dto.getWoId());
            if (wo == null) {
                throw new BusinessException("关联工单不存在");
            }
            if (wo.getWoStatus() == null || (wo.getWoStatus() != Constants.WO_STATUS_PUBLISHED
                    && wo.getWoStatus() != Constants.WO_STATUS_PRODUCING)) {
                throw new BusinessException("关联工单须为已发布或生产中状态");
            }
        }
        String cardNo = trimToNull(dto.getCardNo());
        Long empId = dto.getEmpId();
        BasEmployee employee = null;
        Integer defaultSource;
        if (empId != null) {
            employee = employeeMapper.selectByEmpId(empId);
            if (employee == null) {
                throw new BusinessException("员工不存在");
            }
            if (employee.getStatus() == null || employee.getStatus() != 0) {
                throw new BusinessException("员工「" + employee.getEmpName() + "」已离职，不能上岗");
            }
            if (cardNo != null && !cardNo.equals(employee.getCardNo())) {
                throw new BusinessException("卡号与所选员工不一致");
            }
            if (cardNo == null) {
                cardNo = trimToNull(employee.getCardNo());
            }
            defaultSource = cardNo == null ? Constants.ATTENDANCE_SOURCE_MANUAL : Constants.ATTENDANCE_SOURCE_CARD;
        } else {
            if (cardNo == null) {
                throw new BusinessException("卡号与员工至少填写一项");
            }
            employee = employeeMapper.selectByCardNo(cardNo);
            if (employee != null) {
                if (employee.getStatus() == null || employee.getStatus() != 0) {
                    throw new BusinessException("员工「" + employee.getEmpName() + "」已离职，不能上岗");
                }
                empId = employee.getEmpId();
                defaultSource = Constants.ATTENDANCE_SOURCE_CARD;
            } else {
                // 未知卡号：记录为异常在岗记录，等待补绑员工
                if (attendanceMapper.countOpenByUnknownCard(cardNo) > 0) {
                    throw new BusinessException("该卡号已有未下岗的异常在岗记录");
                }
                LocalDateTime now = nowSeconds();
                String operator = SecurityUtils.getCurrentUsername();
                Attendance abnormal = new Attendance();
                abnormal.setEmpId(null);
                abnormal.setCardNo(cardNo);
                abnormal.setStationId(dto.getStationId());
                abnormal.setWoId(dto.getWoId());
                abnormal.setOnTime(now);
                abnormal.setSource(dto.getSource() == null ? Constants.ATTENDANCE_SOURCE_CARD : dto.getSource());
                abnormal.setStatus(Constants.ATTENDANCE_ABNORMAL);
                String remark = trimToNull(dto.getRemark());
                abnormal.setRemark(remark == null ? "未知卡号，未匹配到员工，请补绑员工" : remark);
                abnormal.setCreateBy(operator);
                abnormal.setCreateTime(now);
                abnormal.setUpdateBy(operator);
                abnormal.setUpdateTime(now);
                attendanceMapper.insert(abnormal);
                return;
            }
        }

        if (employee == null) {
            throw new BusinessException("员工不存在");
        }
        if (attendanceMapper.countOpenByEmpId(empId) > 0) {
            throw new BusinessException("员工「" + employee.getEmpName() + "」已有在岗记录，请先办理下岗");
        }
        boolean bound = false;
        for (BasEmployee e : employeeMapper.selectByStationId(dto.getStationId())) {
            if (e.getEmpId().equals(empId)) {
                bound = true;
                break;
            }
        }
        if (!bound) {
            throw new BusinessException("员工「" + employee.getEmpName() + "」未绑定所选工位，不能上岗");
        }
        LocalDateTime now = nowSeconds();
        String operator = SecurityUtils.getCurrentUsername();
        Attendance attendance = new Attendance();
        attendance.setEmpId(empId);
        attendance.setCardNo(cardNo);
        attendance.setStationId(dto.getStationId());
        attendance.setWoId(dto.getWoId());
        attendance.setOnTime(now);
        attendance.setSource(dto.getSource() == null ? defaultSource : dto.getSource());
        attendance.setStatus(Constants.ATTENDANCE_ON);
        attendance.setRemark(trimToNull(dto.getRemark()));
        attendance.setCreateBy(operator);
        attendance.setCreateTime(now);
        attendance.setUpdateBy(operator);
        attendance.setUpdateTime(now);
        attendanceMapper.insert(attendance);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkOut(Long attId) {
        Attendance attendance = attendanceMapper.selectByIdForUpdate(attId);
        if (attendance == null) {
            throw new BusinessException("上岗记录不存在");
        }
        if (attendance.getStatus() == null || attendance.getStatus() != Constants.ATTENDANCE_ON) {
            throw new BusinessException("仅在岗状态的正常记录可办理下岗");
        }
        LocalDateTime now = nowSeconds();
        LocalDateTime onTime = attendance.getOnTime();
        if (onTime == null || !now.isAfter(onTime)) {
            throw new BusinessException("下岗时间必须晚于上岗时间，请稍后再试");
        }
        long seconds = Duration.between(onTime, now).getSeconds();
        BigDecimal workHours = BigDecimal.valueOf(seconds)
                .divide(BigDecimal.valueOf(3600), 2, RoundingMode.HALF_UP);
        String operator = SecurityUtils.getCurrentUsername();
        int affected = attendanceMapper.updateCheckOut(attId, now, workHours, operator, now);
        if (affected != 1) {
            throw new BusinessException("上岗记录状态已变化，下岗失败");
        }
    }

    private static LocalDateTime nowSeconds() {
        return LocalDateTime.now().withNano(0);
    }

    private static String trimToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }

    private static String normalizeDate(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }
}
