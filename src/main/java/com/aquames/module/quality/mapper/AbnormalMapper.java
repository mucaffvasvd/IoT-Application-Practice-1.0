package com.aquames.module.quality.mapper;

import com.aquames.module.quality.dto.AbnormalQueryDTO;
import com.aquames.module.quality.entity.AbnormalProcess;
import com.aquames.module.quality.vo.AbnormalVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 异常工序记录表 qms_abnormal_process 数据访问。
 */
@Mapper
public interface AbnormalMapper {

    List<AbnormalVO> selectAbnormalList(AbnormalQueryDTO query);

    AbnormalVO selectAbnormalVoById(@Param("abnormalId") Long abnormalId);

    AbnormalProcess selectById(@Param("abnormalId") Long abnormalId);

    AbnormalProcess selectByIdForUpdate(@Param("abnormalId") Long abnormalId);

    int insert(AbnormalProcess record);

    int updateHandle(AbnormalProcess record);
}
