package com.aquames.module.production.mapper;

import com.aquames.module.production.dto.AttendanceQueryDTO;
import com.aquames.module.production.entity.Attendance;
import com.aquames.module.production.vo.AttendanceVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 上岗记录表 prod_attendance 数据访问。
 */
@Mapper
public interface AttendanceMapper {

    List<AttendanceVO> selectAttendanceList(AttendanceQueryDTO query);

    AttendanceVO selectAttendanceVoById(@Param("attId") Long attId);

    Attendance selectById(@Param("attId") Long attId);

    Attendance selectByIdForUpdate(@Param("attId") Long attId);

    int countOpenByEmpId(@Param("empId") Long empId);

    int countOpenByUnknownCard(@Param("cardNo") String cardNo);

    int insert(Attendance attendance);

    int updateCheckOut(@Param("attId") Long attId, @Param("offTime") LocalDateTime offTime,
                       @Param("workHours") BigDecimal workHours, @Param("updateBy") String updateBy,
                       @Param("updateTime") LocalDateTime updateTime);
}
