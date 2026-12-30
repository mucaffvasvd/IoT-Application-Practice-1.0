package com.aquames.module.equipment.mapper;

import com.aquames.module.equipment.dto.PlanQueryDTO;
import com.aquames.module.equipment.entity.MaintenancePlan;
import com.aquames.module.equipment.vo.MaintenancePlanVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 设备保养计划表 eqm_maintenance_plan 数据访问。
 */
@Mapper
public interface MaintenancePlanMapper {

    List<MaintenancePlanVO> selectPlanList(PlanQueryDTO query);

    MaintenancePlanVO selectPlanVoById(@Param("planId") Long planId);

    MaintenancePlan selectByIdForUpdate(@Param("planId") Long planId);

    /** 将已启用且下次保养日期已到的计划标记为 2 已到期 */
    int markDuePlans(@Param("updateBy") String updateBy, @Param("updateTime") LocalDateTime updateTime);

    int insert(MaintenancePlan plan);

    int update(MaintenancePlan plan);

    int updateAfterExecute(@Param("planId") Long planId,
                           @Param("lastDate") LocalDate lastDate,
                           @Param("nextDate") LocalDate nextDate,
                           @Param("status") Integer status,
                           @Param("updateBy") String updateBy,
                           @Param("updateTime") LocalDateTime updateTime);

    int deleteById(@Param("planId") Long planId);

    int countRecordsByPlanId(@Param("planId") Long planId);
}
