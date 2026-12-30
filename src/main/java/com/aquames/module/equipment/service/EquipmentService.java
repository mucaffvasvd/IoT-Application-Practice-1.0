package com.aquames.module.equipment.service;

import com.aquames.common.PageResult;
import com.aquames.module.equipment.dto.EquipmentQueryDTO;
import com.aquames.module.equipment.dto.EquipmentSaveDTO;
import com.aquames.module.equipment.entity.EqmEquipment;
import com.aquames.module.equipment.vo.EquipmentVO;

import java.util.List;

/**
 * 设备台账服务。
 */
public interface EquipmentService {

    PageResult<EquipmentVO> page(EquipmentQueryDTO query);

    EquipmentVO getById(Long equipmentId);

    List<EqmEquipment> options(Integer status);

    void add(EquipmentSaveDTO dto);

    void update(EquipmentSaveDTO dto);

    void delete(Long equipmentId);
}