package com.aquames.module.process.mapper;

import com.aquames.module.process.dto.ProcessQueryDTO;
import com.aquames.module.process.entity.PrcProcess;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 工序表 prc_process 数据访问。
 */
@Mapper
public interface ProcessMapper {

    List<PrcProcess> selectProcessList(ProcessQueryDTO query);

    List<PrcProcess> selectOptions(@Param("status") Integer status);

    PrcProcess selectById(@Param("processId") Long processId);

    int countByCode(@Param("processCode") String processCode, @Param("excludeId") Long excludeId);

    int insert(PrcProcess process);

    int update(PrcProcess process);

    int deleteById(@Param("processId") Long processId);

    int countRouteProcessRef(@Param("processId") Long processId);

    int countProcessStationRef(@Param("processId") Long processId);

    int countProdRef(@Param("processId") Long processId);

    int countQmsRef(@Param("processId") Long processId);
}