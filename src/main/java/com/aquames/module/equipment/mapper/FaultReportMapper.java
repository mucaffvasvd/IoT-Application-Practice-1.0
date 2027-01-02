package com.aquames.module.equipment.mapper;

import com.aquames.module.equipment.dto.FaultQueryDTO;
import com.aquames.module.equipment.entity.FaultReport;
import com.aquames.module.equipment.vo.FaultVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 设备故障上报表 eqm_fault_report 数据访问。
 */
@Mapper
public interface FaultReportMapper {

    List<FaultVO> selectFaultList(FaultQueryDTO query);

    FaultVO selectFaultVoById(@Param("faultId") Long faultId);

    FaultReport selectByIdForUpdate(@Param("faultId") Long faultId);

    /** 待派工故障（status=0），按上报时间正序 */
    List<FaultVO> selectPendingFaults();

    /** 同一设备最近 N 条历史故障，用于故障诊断参考 */
    List<FaultVO> selectRecentByEquipment(@Param("equipmentId") Long equipmentId, @Param("limit") int limit);

    /** 同一设备处理中（0 待派工 / 1 已派工 / 2 维修中）的故障单数量 */
    int countActiveByEquipment(@Param("equipmentId") Long equipmentId);

    String selectMaxFaultNoByPrefix(@Param("prefix") String prefix);

    int insert(FaultReport report);

    int updateStatus(@Param("faultId") Long faultId,
                     @Param("status") Integer status,
                     @Param("updateBy") String updateBy,
                     @Param("updateTime") LocalDateTime updateTime);
}
