package com.aquames.module.equipment.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.framework.security.SecurityUtils;
import com.aquames.module.base.entity.BasOrganization;
import com.aquames.module.base.mapper.OrgMapper;
import com.aquames.module.equipment.dto.EquipmentQueryDTO;
import com.aquames.module.equipment.dto.EquipmentSaveDTO;
import com.aquames.module.equipment.entity.EqmEquipment;
import com.aquames.module.equipment.mapper.EquipmentMapper;
import com.aquames.module.equipment.service.EquipmentService;
import com.aquames.module.equipment.vo.EquipmentVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 设备台账服务实现。
 */
@Service
public class EquipmentServiceImpl implements EquipmentService {

    private final EquipmentMapper equipmentMapper;
    private final OrgMapper orgMapper;

    public EquipmentServiceImpl(EquipmentMapper equipmentMapper, OrgMapper orgMapper) {
        this.equipmentMapper = equipmentMapper;
        this.orgMapper = orgMapper;
    }

    @Override
    public PageResult<EquipmentVO> page(EquipmentQueryDTO query) {
        query.setEquipmentCode(trimToNull(query.getEquipmentCode()));
        query.setEquipmentName(trimToNull(query.getEquipmentName()));
        query.setEquipmentType(trimToNull(query.getEquipmentType()));
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<EquipmentVO> list = equipmentMapper.selectEquipmentList(query);
        PageInfo<EquipmentVO> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    public EquipmentVO getById(Long equipmentId) {
        EquipmentVO vo = equipmentMapper.selectEquipmentVoById(equipmentId);
        if (vo == null) {
            throw new BusinessException("设备不存在");
        }
        return vo;
    }

    @Override
    public List<EqmEquipment> options(Integer status) {
        return equipmentMapper.selectOptions(status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(EquipmentSaveDTO dto) {
        String code = dto.getEquipmentCode().trim();
        if (equipmentMapper.countByCode(code, null) > 0) {
            throw new BusinessException("设备编码已存在");
        }
        validateOrg(dto.getOrgId());
        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        EqmEquipment equipment = new EqmEquipment();
        equipment.setEquipmentCode(code);
        equipment.setEquipmentName(dto.getEquipmentName().trim());
        equipment.setEquipmentType(dto.getEquipmentType().trim());
        equipment.setSpec(trimToNull(dto.getSpec()));
        equipment.setOrgId(dto.getOrgId());
        equipment.setPurchaseDate(dto.getPurchaseDate());
        equipment.setStatus(dto.getStatus() == null ? Constants.EQUIP_STATUS_NORMAL : dto.getStatus());
        equipment.setRemark(trimToNull(dto.getRemark()));
        equipment.setCreateBy(operator);
        equipment.setCreateTime(now);
        equipment.setUpdateBy(operator);
        equipment.setUpdateTime(now);
        equipmentMapper.insert(equipment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(EquipmentSaveDTO dto) {
        if (dto.getEquipmentId() == null) {
            throw new BusinessException("设备ID不能为空");
        }
        EquipmentVO existing = equipmentMapper.selectEquipmentVoById(dto.getEquipmentId());
        if (existing == null) {
            throw new BusinessException("设备不存在");
        }
        String code = dto.getEquipmentCode().trim();
        if (equipmentMapper.countByCode(code, existing.getEquipmentId()) > 0) {
            throw new BusinessException("设备编码已存在");
        }
        validateOrg(dto.getOrgId());
        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        EqmEquipment equipment = new EqmEquipment();
        equipment.setEquipmentId(existing.getEquipmentId());
        equipment.setEquipmentCode(code);
        equipment.setEquipmentName(dto.getEquipmentName().trim());
        equipment.setEquipmentType(dto.getEquipmentType().trim());
        equipment.setSpec(trimToNull(dto.getSpec()));
        equipment.setOrgId(dto.getOrgId());
        equipment.setPurchaseDate(dto.getPurchaseDate());
        equipment.setStatus(dto.getStatus() == null ? existing.getStatus() : dto.getStatus());
        equipment.setRemark(trimToNull(dto.getRemark()));
        equipment.setUpdateBy(operator);
        equipment.setUpdateTime(now);
        equipmentMapper.update(equipment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long equipmentId) {
        EquipmentVO existing = equipmentMapper.selectEquipmentVoById(equipmentId);
        if (existing == null) {
            throw new BusinessException("设备不存在");
        }
        if (equipmentMapper.countMaintenancePlanRef(equipmentId) > 0
                || equipmentMapper.countMaintenanceRecordRef(equipmentId) > 0) {
            throw new BusinessException("该设备存在保养计划或保养记录，不能删除");
        }
        if (equipmentMapper.countFaultReportRef(equipmentId) > 0) {
            throw new BusinessException("该设备存在故障上报记录，不能删除");
        }
        if (equipmentMapper.countColRecordRef(equipmentId) > 0) {
            throw new BusinessException("该设备存在数据采集记录，不能删除");
        }
        if (equipmentMapper.countProcessStationRef(equipmentId) > 0) {
            throw new BusinessException("该设备已被工序工站绑定为采集设备，不能删除");
        }
        equipmentMapper.deleteById(equipmentId);
    }

    private void validateOrg(Long orgId) {
        if (orgId == null) {
            return;
        }
        BasOrganization org = orgMapper.selectById(orgId);
        if (org == null) {
            throw new BusinessException("安装位置组织不存在");
        }
        if (org.getOrgType() == null || org.getOrgType() != Constants.ORG_TYPE_WORKSTATION) {
            throw new BusinessException("安装位置必须选择工位（组织类型为工位）");
        }
    }

    private static String trimToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }
}