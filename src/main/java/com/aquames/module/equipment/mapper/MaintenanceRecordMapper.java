package com.aquames.module.equipment.mapper;

import com.aquames.module.equipment.dto.RecordQueryDTO;
import com.aquames.module.equipment.entity.MaintenanceRecord;
import com.aquames.module.equipment.vo.MaintenanceRecordVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * 设备保养记录表 eqm_maintenance_record 数据访问。
 */
@Mapper
public interface MaintenanceRecordMapper {

    List<MaintenanceRecordVO> selectRecordList(RecordQueryDTO query);

    int insert(MaintenanceRecord record);

    int countByPlanId(@Param("planId") Long planId);

    int countByPlanAndDate(@Param("planId") Long planId, @Param("doneDate") LocalDate doneDate);
}
