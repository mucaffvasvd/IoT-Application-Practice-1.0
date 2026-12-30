package com.aquames.module.base.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.framework.security.SecurityUtils;
import com.aquames.module.base.dto.EmployeeQueryDTO;
import com.aquames.module.base.dto.EmployeeSaveDTO;
import com.aquames.module.base.entity.BasEmployee;
import com.aquames.module.base.entity.BasEmployeeStation;
import com.aquames.module.base.entity.BasOrganization;
import com.aquames.module.base.mapper.EmployeeMapper;
import com.aquames.module.base.mapper.EmployeeStationMapper;
import com.aquames.module.base.mapper.OrgMapper;
import com.aquames.module.base.service.EmployeeService;
import com.aquames.module.base.vo.EmployeeVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 员工档案服务实现：维护员工主数据，并与员工工位表的主岗记录双向同步。
 */
@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeMapper employeeMapper;
    private final EmployeeStationMapper stationMapper;
    private final OrgMapper orgMapper;

    public EmployeeServiceImpl(EmployeeMapper employeeMapper, EmployeeStationMapper stationMapper, OrgMapper orgMapper) {
        this.employeeMapper = employeeMapper;
        this.stationMapper = stationMapper;
        this.orgMapper = orgMapper;
    }

    @Override
    public PageResult<EmployeeVO> page(EmployeeQueryDTO query) {
        query.setEmpNo(trimToNull(query.getEmpNo()));
        query.setEmpName(trimToNull(query.getEmpName()));
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<EmployeeVO> list = employeeMapper.selectEmployeeList(query);
        PageInfo<EmployeeVO> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    public EmployeeVO getById(Long empId) {
        EmployeeVO vo = employeeMapper.selectEmployeeById(empId);
        if (vo == null) {
            throw new BusinessException("员工不存在");
        }
        return vo;
    }

    @Override
    public List<BasEmployee> options() {
        return employeeMapper.selectSimpleList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(EmployeeSaveDTO dto) {
        String empNo = dto.getEmpNo().trim();
        if (employeeMapper.countByEmpNo(empNo, null) > 0) {
            throw new BusinessException("工号已存在");
        }
        String cardNo = trimToNull(dto.getCardNo());
        if (cardNo != null && employeeMapper.countByCardNo(cardNo, null) > 0) {
            throw new BusinessException("一卡通卡号已被其他员工使用");
        }
        validateOrg(dto.getOrgId());
        Long stationId = normalizeId(dto.getStationId());
        validateStation(stationId);

        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        BasEmployee employee = new BasEmployee();
        employee.setEmpNo(empNo);
        employee.setEmpName(dto.getEmpName().trim());
        employee.setGender(dto.getGender() == null ? 0 : dto.getGender());
        employee.setCardNo(cardNo);
        employee.setPhone(trimToNull(dto.getPhone()));
        employee.setPost(trimToNull(dto.getPost()));
        employee.setOrgId(dto.getOrgId());
        employee.setStationId(stationId);
        employee.setHireDate(dto.getHireDate());
        employee.setStatus(dto.getStatus() == null ? Constants.EMP_ON_JOB : dto.getStatus());
        employee.setCreateBy(operator);
        employee.setCreateTime(now);
        employee.setUpdateBy(operator);
        employee.setUpdateTime(now);
        employeeMapper.insert(employee);

        if (stationId != null) {
            BasEmployeeStation binding = new BasEmployeeStation();
            binding.setEmpId(employee.getEmpId());
            binding.setStationId(stationId);
            binding.setIsPrimary("1");
            binding.setBindTime(now);
            stationMapper.insert(binding);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(EmployeeSaveDTO dto) {
        if (dto.getEmpId() == null) {
            throw new BusinessException("员工ID不能为空");
        }
        EmployeeVO existing = employeeMapper.selectEmployeeById(dto.getEmpId());
        if (existing == null) {
            throw new BusinessException("员工不存在");
        }
        String empNo = dto.getEmpNo().trim();
        if (employeeMapper.countByEmpNo(empNo, existing.getEmpId()) > 0) {
            throw new BusinessException("工号已存在");
        }
        String cardNo = trimToNull(dto.getCardNo());
        if (cardNo != null && employeeMapper.countByCardNo(cardNo, existing.getEmpId()) > 0) {
            throw new BusinessException("一卡通卡号已被其他员工使用");
        }
        validateOrg(dto.getOrgId());
        Long stationId = normalizeId(dto.getStationId());
        validateStation(stationId);

        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        BasEmployee employee = new BasEmployee();
        employee.setEmpId(existing.getEmpId());
        employee.setEmpNo(empNo);
        employee.setEmpName(dto.getEmpName().trim());
        employee.setGender(dto.getGender() == null ? 0 : dto.getGender());
        employee.setCardNo(cardNo);
        employee.setPhone(trimToNull(dto.getPhone()));
        employee.setPost(trimToNull(dto.getPost()));
        employee.setOrgId(dto.getOrgId());
        employee.setStationId(stationId);
        employee.setHireDate(dto.getHireDate());
        employee.setStatus(dto.getStatus() == null ? existing.getStatus() : dto.getStatus());
        employee.setUpdateBy(operator);
        employee.setUpdateTime(now);
        employeeMapper.update(employee);

        syncDefaultStation(existing.getEmpId(), stationId, operator, now);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long empId) {
        EmployeeVO existing = employeeMapper.selectEmployeeById(empId);
        if (existing == null) {
            throw new BusinessException("员工不存在");
        }
        if (employeeMapper.countTransactionRef(empId) > 0) {
            throw new BusinessException("该员工存在库存流水记录（作为操作人），不能删除");
        }
        if (employeeMapper.countProdRef(empId) > 0) {
            throw new BusinessException("该员工存在生产派工/考勤/报工记录，不能删除");
        }
        if (employeeMapper.countQmsRef(empId) > 0) {
            throw new BusinessException("该员工存在质量检验/违规/异常处理记录，不能删除");
        }
        if (employeeMapper.countEqmRef(empId) > 0) {
            throw new BusinessException("该员工存在设备保养/故障/维修记录，不能删除");
        }
        stationMapper.deleteByEmpId(empId);
        employeeMapper.deleteById(empId);
    }

    /** 根据默认工位同步主岗绑定：stationId 为空则清空主岗标记；非空则确保绑定存在并置为主岗 */
    private void syncDefaultStation(Long empId, Long stationId, String operator, LocalDateTime now) {
        if (stationId == null) {
            stationMapper.clearPrimaryByEmpId(empId, null);
            return;
        }
        stationMapper.clearPrimaryByEmpId(empId, stationId);
        BasEmployeeStation binding = stationMapper.selectOne(empId, stationId);
        if (binding == null) {
            binding = new BasEmployeeStation();
            binding.setEmpId(empId);
            binding.setStationId(stationId);
            binding.setIsPrimary("1");
            binding.setBindTime(now);
            stationMapper.insert(binding);
        } else if (!"1".equals(binding.getIsPrimary())) {
            stationMapper.updatePrimary(empId, stationId, "1");
        }
    }

    private void validateOrg(Long orgId) {
        if (orgId == null || orgMapper.selectById(orgId) == null) {
            throw new BusinessException("所属组织不存在");
        }
    }

    private void validateStation(Long stationId) {
        if (stationId == null) {
            return;
        }
        BasOrganization station = orgMapper.selectById(stationId);
        if (station == null) {
            throw new BusinessException("默认工位不存在");
        }
        if (station.getOrgType() == null || station.getOrgType() != Constants.ORG_TYPE_WORKSTATION) {
            throw new BusinessException("默认工位必须选择工位类型（组织类型为工位）");
        }
    }

    private static Long normalizeId(Long id) {
        return id == null || id <= 0 ? null : id;
    }

    private static String trimToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }
}