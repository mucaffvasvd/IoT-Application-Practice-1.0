package com.aquames.module.equipment.mapper;

import com.aquames.module.equipment.dto.EquipmentQueryDTO;
import com.aquames.module.equipment.entity.EqmEquipment;
import com.aquames.module.equipment.vo.EquipmentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 设备台账表 eqm_equipment 数据访问。
 */
@Mapper
public interface EquipmentMapper {

    List<EquipmentVO> selectEquipmentList(EquipmentQueryDTO query);

    List<EqmEquipment> selectOptions(@Param("status") Integer status);

    EquipmentVO selectEquipmentVoById(@Param("equipmentId") Long equipmentId);

    int countByCode(@Param("equipmentCode") String equipmentCode, @Param("excludeId") Long excludeId);

    int insert(EqmEquipment equipment);

    int update(EqmEquipment equipment);

    int deleteById(@Param("equipmentId") Long equipmentId);

    int countMaintenancePlanRef(@Param("equipmentId") Long equipmentId);

    int countMaintenanceRecordRef(@Param("equipmentId") Long equipmentId);

    int countFaultReportRef(@Param("equipmentId") Long equipmentId);

    int countColRecordRef(@Param("equipmentId") Long equipmentId);

    int countProcessStationRef(@Param("equipmentId") Long equipmentId);
}