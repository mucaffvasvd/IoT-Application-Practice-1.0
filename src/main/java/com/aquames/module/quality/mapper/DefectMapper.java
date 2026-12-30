package com.aquames.module.quality.mapper;

import com.aquames.module.quality.dto.DefectQueryDTO;
import com.aquames.module.quality.entity.DefectRecord;
import com.aquames.module.quality.vo.DefectVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 残次品记录表 qms_defect 数据访问。
 */
@Mapper
public interface DefectMapper {

    List<DefectVO> selectDefectList(DefectQueryDTO query);

    DefectVO selectDefectVoById(@Param("defectId") Long defectId);

    DefectRecord selectById(@Param("defectId") Long defectId);

    DefectRecord selectByIdForUpdate(@Param("defectId") Long defectId);

    String selectMaxDefectNoByPrefix(@Param("prefix") String prefix);

    int insert(DefectRecord record);

    int updateHandle(DefectRecord record);

    int deleteById(@Param("defectId") Long defectId);

    /** 工单+工序累计报工总片数（prod_wo_process.finish_qty，由报工汇总维护） */
    int sumReportedPieces(@Param("woId") Long woId, @Param("processId") Long processId);
}
