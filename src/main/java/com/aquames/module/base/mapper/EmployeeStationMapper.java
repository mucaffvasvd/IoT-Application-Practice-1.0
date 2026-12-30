package com.aquames.module.base.mapper;

import com.aquames.module.base.dto.EmployeeStationQueryDTO;
import com.aquames.module.base.entity.BasEmployeeStation;
import com.aquames.module.base.vo.EmployeeStationVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 员工工位表 bas_employee_station 数据访问。
 */
@Mapper
public interface EmployeeStationMapper {

    List<EmployeeStationVO> selectStationList(EmployeeStationQueryDTO query);

    BasEmployeeStation selectOne(@Param("empId") Long empId, @Param("stationId") Long stationId);

    int insert(BasEmployeeStation binding);

    int updatePrimary(@Param("empId") Long empId, @Param("stationId") Long stationId,
                      @Param("isPrimary") String isPrimary);

    int clearPrimaryByEmpId(@Param("empId") Long empId, @Param("excludeStationId") Long excludeStationId);

    int delete(@Param("empId") Long empId, @Param("stationId") Long stationId);

    int deleteByEmpId(@Param("empId") Long empId);

    int countByEmpId(@Param("empId") Long empId);

    int countByStationId(@Param("stationId") Long stationId);
}