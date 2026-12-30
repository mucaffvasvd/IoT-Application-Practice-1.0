package com.aquames.module.base.mapper;

import com.aquames.module.base.dto.EmployeeQueryDTO;
import com.aquames.module.base.entity.BasEmployee;
import com.aquames.module.base.vo.EmployeeVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 员工表 bas_employee 数据访问。
 */
@Mapper
public interface EmployeeMapper {

    List<EmployeeVO> selectEmployeeList(EmployeeQueryDTO query);

    EmployeeVO selectEmployeeById(@Param("empId") Long empId);

    BasEmployee selectByEmpNo(@Param("empNo") String empNo);

    BasEmployee selectByEmpId(@Param("empId") Long empId);

    BasEmployee selectByCardNo(@Param("cardNo") String cardNo);

    List<BasEmployee> selectByStationId(@Param("stationId") Long stationId);

    List<BasEmployee> selectSimpleList();

    int countByEmpNo(@Param("empNo") String empNo, @Param("excludeId") Long excludeId);

    int countByCardNo(@Param("cardNo") String cardNo, @Param("excludeId") Long excludeId);

    int insert(BasEmployee employee);

    int update(BasEmployee employee);

    int updateDefaultStation(@Param("empId") Long empId, @Param("stationId") Long stationId,
                             @Param("updateBy") String updateBy, @Param("updateTime") LocalDateTime updateTime);

    int deleteById(@Param("empId") Long empId);

    int countTransactionRef(@Param("empId") Long empId);

    int countProdRef(@Param("empId") Long empId);

    int countQmsRef(@Param("empId") Long empId);

    int countEqmRef(@Param("empId") Long empId);
}