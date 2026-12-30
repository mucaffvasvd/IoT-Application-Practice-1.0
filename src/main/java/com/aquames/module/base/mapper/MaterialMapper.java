package com.aquames.module.base.mapper;

import com.aquames.module.base.dto.MaterialQueryDTO;
import com.aquames.module.base.entity.BasMaterial;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 物料产品表 bas_material 数据访问。
 */
@Mapper
public interface MaterialMapper {

    List<BasMaterial> selectMaterialList(MaterialQueryDTO query);

    BasMaterial selectById(@Param("materialId") Long materialId);

    BasMaterial selectByCode(@Param("materialCode") String materialCode);

    List<BasMaterial> selectOptions(@Param("materialType") Integer materialType,
                                    @Param("status") Integer status);

    int countByCode(@Param("materialCode") String materialCode, @Param("excludeId") Long excludeId);

    int insert(BasMaterial material);

    int update(BasMaterial material);

    int deleteById(@Param("materialId") Long materialId);

    int countBomProductRef(@Param("materialId") Long materialId);

    int countBomItemRef(@Param("materialId") Long materialId);

    int countBatchRef(@Param("materialId") Long materialId);

    int countTransactionRef(@Param("materialId") Long materialId);

    int countOtherRef(@Param("materialId") Long materialId);
}