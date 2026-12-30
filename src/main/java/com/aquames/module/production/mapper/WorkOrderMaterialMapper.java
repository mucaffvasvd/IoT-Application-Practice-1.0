package com.aquames.module.production.mapper;

import com.aquames.module.production.entity.WorkOrderMaterial;
import com.aquames.module.production.vo.WorkOrderMaterialVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 工单物料需求表 prod_wo_material 数据访问。
 */
@Mapper
public interface WorkOrderMaterialMapper {

    List<WorkOrderMaterialVO> selectByWoId(@Param("woId") Long woId);

    int deleteByWoId(@Param("woId") Long woId);

    int insertBatch(@Param("list") List<WorkOrderMaterial> list);

    int updatePreparedByWoId(@Param("woId") Long woId, @Param("updateBy") String updateBy,
                             @Param("updateTime") LocalDateTime updateTime);
}
