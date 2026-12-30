package com.aquames.module.process.mapper;

import com.aquames.module.process.dto.ProcessStationQueryDTO;
import com.aquames.module.process.entity.PrcProcessStation;
import com.aquames.module.process.vo.ProcessStationVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 工序工站表 prc_process_station 数据访问。
 */
@Mapper
public interface ProcessStationMapper {

    List<ProcessStationVO> selectProcessStationList(ProcessStationQueryDTO query);

    PrcProcessStation selectByKey(@Param("processId") Long processId, @Param("stationId") Long stationId);

    int insert(PrcProcessStation processStation);

    int update(PrcProcessStation processStation);

    int deleteByKey(@Param("processId") Long processId, @Param("stationId") Long stationId);
}