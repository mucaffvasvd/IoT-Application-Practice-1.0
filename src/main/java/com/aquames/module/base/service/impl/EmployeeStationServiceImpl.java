package com.aquames.module.base.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.framework.security.SecurityUtils;
import com.aquames.module.base.dto.EmployeeStationQueryDTO;
import com.aquames.module.base.dto.EmployeeStationSaveDTO;
import com.aquames.module.base.entity.BasEmployee;
import com.aquames.module.base.entity.BasEmployeeStation;
import com.aquames.module.base.entity.BasOrganization;
import com.aquames.module.base.mapper.EmployeeMapper;
import com.aquames.module.base.mapper.EmployeeStationMapper;
import com.aquames.module.base.mapper.OrgMapper;
import com.aquames.module.base.service.EmployeeStationService;
import com.aquames.module.base.vo.EmployeeStationVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 员工工位绑定服务实现：主岗唯一，并与 bas_employee.station_id 保持一致。
 */
@Service
public class EmployeeStationServiceImpl implements EmployeeStationService {

    private final EmployeeStationMapper stationMapper;
    private final EmployeeMapper employeeMapper;
    private final OrgMapper orgMapper;

    public EmployeeStationServiceImpl(EmployeeStationMapper stationMapper, EmployeeMapper employeeMapper,
                                      OrgMapper orgMapper) {
        this.stationMapper = stationMapper;
        this.employeeMapper = employeeMapper;
        this.orgMapper = orgMapper;
    }

    @Override
    public PageResult<EmployeeStationVO> page(EmployeeStationQueryDTO query) {
        query.setEmpNo(trimToNull(query.getEmpNo()));
        query.setEmpName(trimToNull(query.getEmpName()));
        query.setIsPrimary(trimToNull(query.getIsPrimary()));
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<EmployeeStationVO> list = stationMapper.selectStationList(query);
        PageInfo<EmployeeStationVO> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(EmployeeStationSaveDTO dto) {
        findEmployee(dto.getEmpId());
        validateStation(dto.getStationId());
        if (stationMapper.selectOne(dto.getEmpId(), dto.getStationId()) != null) {
            throw new BusinessException("该员工已绑定此工位");
        }
        String isPrimary = dto.getIsPrimary() == null ? "1" : dto.getIsPrimary();
        LocalDateTime now = LocalDateTime.now();
        if ("1".equals(isPrimary)) {
            stationMapper.clearPrimaryByEmpId(dto.getEmpId(), dto.getStationId());
        }
        BasEmployeeStation binding = new BasEmployeeStation();
        binding.setEmpId(dto.getEmpId());
        binding.setStationId(dto.getStationId());
        binding.setIsPrimary(isPrimary);
        binding.setBindTime(now);
        stationMapper.insert(binding);
        if ("1".equals(isPrimary)) {
            employeeMapper.updateDefaultStation(dto.getEmpId(), dto.getStationId(),
                    SecurityUtils.getCurrentUsername(), now);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePrimary(EmployeeStationSaveDTO dto) {
        if (dto.getEmpId() == null || dto.getStationId() == null) {
            throw new BusinessException("员工和工位不能为空");
        }
        BasEmployeeStation existing = stationMapper.selectOne(dto.getEmpId(), dto.getStationId());
        if (existing == null) {
            throw new BusinessException("员工工位绑定关系不存在");
        }
        String target = dto.getIsPrimary() == null ? existing.getIsPrimary() : dto.getIsPrimary();
        LocalDateTime now = LocalDateTime.now();
        if ("1".equals(target)) {
            stationMapper.clearPrimaryByEmpId(dto.getEmpId(), dto.getStationId());
            stationMapper.updatePrimary(dto.getEmpId(), dto.getStationId(), "1");
            employeeMapper.updateDefaultStation(dto.getEmpId(), dto.getStationId(),
                    SecurityUtils.getCurrentUsername(), now);
        } else {
            stationMapper.updatePrimary(dto.getEmpId(), dto.getStationId(), "0");
            BasEmployee employee = findEmployee(dto.getEmpId());
            if (dto.getStationId().equals(employee.getStationId())) {
                employeeMapper.updateDefaultStation(dto.getEmpId(), null,
                        SecurityUtils.getCurrentUsername(), now);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long empId, Long stationId) {
        if (empId == null || stationId == null) {
            throw new BusinessException("员工和工位不能为空");
        }
        BasEmployeeStation existing = stationMapper.selectOne(empId, stationId);
        if (existing == null) {
            throw new BusinessException("员工工位绑定关系不存在");
        }
        BasEmployee employee = findEmployee(empId);
        stationMapper.delete(empId, stationId);
        if (stationId.equals(employee.getStationId())) {
            employeeMapper.updateDefaultStation(empId, null, SecurityUtils.getCurrentUsername(), LocalDateTime.now());
        }
    }

    private BasEmployee findEmployee(Long empId) {
        if (empId == null) {
            throw new BusinessException("员工不能为空");
        }
        BasEmployee employee = employeeMapper.selectByEmpId(empId);
        if (employee == null) {
            throw new BusinessException("员工不存在");
        }
        return employee;
    }

    private void validateStation(Long stationId) {
        if (stationId == null) {
            throw new BusinessException("工位不能为空");
        }
        BasOrganization station = orgMapper.selectById(stationId);
        if (station == null) {
            throw new BusinessException("工位不存在");
        }
        if (station.getOrgType() == null || station.getOrgType() != Constants.ORG_TYPE_WORKSTATION) {
            throw new BusinessException("只能绑定工位类型的组织（组织类型为工位）");
        }
    }

    private static String trimToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }
}