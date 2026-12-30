package com.aquames.module.quality.mapper;

import com.aquames.module.quality.dto.ViolationQueryDTO;
import com.aquames.module.quality.entity.ViolationRecord;
import com.aquames.module.quality.vo.ViolationVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 违规记录表 qms_violation 数据访问。
 */
@Mapper
public interface ViolationMapper {

    List<ViolationVO> selectViolationList(ViolationQueryDTO query);

    ViolationVO selectViolationVoById(@Param("violationId") Long violationId);

    ViolationRecord selectById(@Param("violationId") Long violationId);

    ViolationRecord selectByIdForUpdate(@Param("violationId") Long violationId);

    int insert(ViolationRecord record);

    int updateHandle(@Param("violationId") Long violationId,
                     @Param("handleResult") String handleResult,
                     @Param("updateBy") String updateBy,
                     @Param("updateTime") LocalDateTime updateTime);

    int deleteById(@Param("violationId") Long violationId);
}
