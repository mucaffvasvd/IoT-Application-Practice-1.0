package com.aquames.module.process.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.framework.security.SecurityUtils;
import com.aquames.module.base.entity.BasOrganization;
import com.aquames.module.base.mapper.OrgMapper;
import com.aquames.module.equipment.mapper.EquipmentMapper;
import com.aquames.module.process.dto.ProcessQueryDTO;
import com.aquames.module.process.dto.ProcessSaveDTO;
import com.aquames.module.process.dto.ProcessStationQueryDTO;
import com.aquames.module.process.dto.ProcessStationSaveDTO;
import com.aquames.module.process.entity.PrcProcess;
import com.aquames.module.process.entity.PrcProcessStation;
import com.aquames.module.process.mapper.ProcessMapper;
import com.aquames.module.process.mapper.ProcessStationMapper;
import com.aquames.module.process.service.ProcessService;
import com.aquames.module.process.vo.ProcessStationVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 工序与工序工站服务实现。
 */
@Service
public class ProcessServiceImpl implements ProcessService {

    private final ProcessMapper processMapper;
    private final ProcessStationMapper processStationMapper;
    private final OrgMapper orgMapper;
    private final EquipmentMapper equipmentMapper;

    public ProcessServiceImpl(ProcessMapper processMapper, ProcessStationMapper processStationMapper,
                              OrgMapper orgMapper, EquipmentMapper equipmentMapper) {
        this.processMapper = processMapper;
        this.processStationMapper = processStationMapper;
        this.orgMapper = orgMapper;
        this.equipmentMapper = equipmentMapper;
    }

    @Override
    public PageResult<PrcProcess> page(ProcessQueryDTO query) {
        query.setProcessCode(trimToNull(query.getProcessCode()));
        query.setProcessName(trimToNull(query.getProcessName()));
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<PrcProcess> list = processMapper.selectProcessList(query);
        PageInfo<PrcProcess> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    public List<PrcProcess> options(Integer status) {
        return processMapper.selectOptions(status);
    }

    @Override
    public PrcProcess getById(Long processId) {
        PrcProcess process = processMapper.selectById(processId);
        if (process == null) {
            throw new BusinessException("工序不存在");
        }
        return process;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(ProcessSaveDTO dto) {
        String code = dto.getProcessCode().trim();
        if (processMapper.countByCode(code, null) > 0) {
            throw new BusinessException("工序编码已存在");
        }
        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        PrcProcess process = new PrcProcess();
        process.setProcessCode(code);
        process.setProcessName(dto.getProcessName().trim());
        process.setStdHours(dto.getStdHours() == null ? BigDecimal.ZERO : dto.getStdHours());
        process.setIsQc(dto.getIsQc() == null ? 0 : dto.getIsQc());
        process.setSortNo(dto.getSortNo() == null ? 0 : dto.getSortNo());
        process.setStatus(dto.getStatus() == null ? Constants.PROCESS_ENABLED : dto.getStatus());
        process.setRemark(trimToNull(dto.getRemark()));
        process.setCreateBy(operator);
        process.setCreateTime(now);
        process.setUpdateBy(operator);
        process.setUpdateTime(now);
        processMapper.insert(process);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ProcessSaveDTO dto) {
        if (dto.getProcessId() == null) {
            throw new BusinessException("工序ID不能为空");
        }
        PrcProcess existing = processMapper.selectById(dto.getProcessId());
        if (existing == null) {
            throw new BusinessException("工序不存在");
        }
        String code = dto.getProcessCode().trim();
        if (processMapper.countByCode(code, existing.getProcessId()) > 0) {
            throw new BusinessException("工序编码已存在");
        }
        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        PrcProcess process = new PrcProcess();
        process.setProcessId(existing.getProcessId());
        process.setProcessCode(code);
        process.setProcessName(dto.getProcessName().trim());
        process.setStdHours(dto.getStdHours() == null ? existing.getStdHours() : dto.getStdHours());
        process.setIsQc(dto.getIsQc() == null ? existing.getIsQc() : dto.getIsQc());
        process.setSortNo(dto.getSortNo() == null ? existing.getSortNo() : dto.getSortNo());
        process.setStatus(dto.getStatus() == null ? existing.getStatus() : dto.getStatus());
        process.setRemark(trimToNull(dto.getRemark()));
        process.setUpdateBy(operator);
        process.setUpdateTime(now);
        processMapper.update(process);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long processId) {
        PrcProcess existing = processMapper.selectById(processId);
        if (existing == null) {
            throw new BusinessException("工序不存在");
        }
        if (processMapper.countRouteProcessRef(processId) > 0) {
            throw new BusinessException("该工序已被工艺路线引用，不能删除");
        }
        if (processMapper.countProcessStationRef(processId) > 0) {
            throw new BusinessException("该工序已配置工站，不能删除");
        }
        if (processMapper.countProdRef(processId) > 0) {
            throw new BusinessException("该工序已被生产工单或报工记录引用，不能删除");
        }
        if (processMapper.countQmsRef(processId) > 0) {
            throw new BusinessException("该工序已被质量记录引用，不能删除");
        }
        processMapper.deleteById(processId);
    }

    @Override
    public PageResult<ProcessStationVO> pageStation(ProcessStationQueryDTO query) {
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<ProcessStationVO> list = processStationMapper.selectProcessStationList(query);
        PageInfo<ProcessStationVO> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addStation(ProcessStationSaveDTO dto) {
        PrcProcess process = processMapper.selectById(dto.getProcessId());
        if (process == null) {
            throw new BusinessException("工序不存在");
        }
        BasOrganization station = orgMapper.selectById(dto.getStationId());
        if (station == null) {
            throw new BusinessException("工站不存在");
        }
        if (station.getOrgType() == null || station.getOrgType() != Constants.ORG_TYPE_STATION) {
            throw new BusinessException("工序工站必须选择组织类型为「工站」的节点");
        }
        if (station.getStatus() != null && station.getStatus() != 0) {
            throw new BusinessException("工站「" + station.getOrgName() + "」已停用，不能配置工序工站");
        }
        if (processStationMapper.selectByKey(dto.getProcessId(), dto.getStationId()) != null) {
            throw new BusinessException("该工序已配置此工站，不能重复添加");
        }
        validateEquipment(dto.getEquipmentId());
        PrcProcessStation ps = new PrcProcessStation();
        ps.setProcessId(dto.getProcessId());
        ps.setStationId(dto.getStationId());
        ps.setEquipmentId(dto.getEquipmentId());
        ps.setCollectMode(dto.getCollectMode() == null ? Constants.COLLECT_MODE_MANUAL : dto.getCollectMode());
        ps.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        processStationMapper.insert(ps);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStation(ProcessStationSaveDTO dto) {
        PrcProcessStation existing = processStationMapper.selectByKey(dto.getProcessId(), dto.getStationId());
        if (existing == null) {
            throw new BusinessException("工序工站配置不存在");
        }
        validateEquipment(dto.getEquipmentId());
        PrcProcessStation ps = new PrcProcessStation();
        ps.setProcessId(existing.getProcessId());
        ps.setStationId(existing.getStationId());
        ps.setEquipmentId(dto.getEquipmentId());
        ps.setCollectMode(dto.getCollectMode() == null ? existing.getCollectMode() : dto.getCollectMode());
        ps.setStatus(dto.getStatus() == null ? existing.getStatus() : dto.getStatus());
        processStationMapper.update(ps);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteStation(Long processId, Long stationId) {
        PrcProcessStation existing = processStationMapper.selectByKey(processId, stationId);
        if (existing == null) {
            throw new BusinessException("工序工站配置不存在");
        }
        processStationMapper.deleteByKey(processId, stationId);
    }

    private void validateEquipment(Long equipmentId) {
        if (equipmentId == null) {
            return;
        }
        if (equipmentMapper.selectEquipmentVoById(equipmentId) == null) {
            throw new BusinessException("采集设备不存在");
        }
    }

    private static String trimToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }
}