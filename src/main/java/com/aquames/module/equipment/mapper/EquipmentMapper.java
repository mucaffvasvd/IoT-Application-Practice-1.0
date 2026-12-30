package com.aquames.module.equipment.mapper;

import com.aquames.module.base.entity.BasEmployee;
import com.aquames.module.equipment.dto.EquipmentQueryDTO;
import com.aquames.module.equipment.entity.EqmEquipment;
import com.aquames.module.equipment.vo.EquipmentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 设备台账表 eqm_equipment 数据访问。
 */
@Mapper
public interface EquipmentMapper {

    List<EquipmentVO> selectEquipmentList(EquipmentQueryDTO query);

    List<EqmEquipment> selectOptions(@Param("status") Integer status);

    EquipmentVO selectEquipmentVoById(@Param("equipmentId") Long equipmentId);

    EqmEquipment selectById(@Param("equipmentId") Long equipmentId);

    EqmEquipment selectByIdForUpdate(@Param("equipmentId") Long equipmentId);

    int updateStatus(@Param("equipmentId") Long equipmentId,
                     @Param("status") Integer status,
                     @Param("updateBy") String updateBy,
                     @Param("updateTime") LocalDateTime updateTime);

    /** 在职且关联了启用账号（sys_user.status=0）的员工，设备维修员优先，供派工选择 */
    List<BasEmployee> selectRepairerOptions();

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