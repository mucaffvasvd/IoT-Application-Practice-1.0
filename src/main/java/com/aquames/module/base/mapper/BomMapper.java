package com.aquames.module.base.mapper;

import com.aquames.module.base.dto.BomQueryDTO;
import com.aquames.module.base.entity.BasBom;
import com.aquames.module.base.vo.BomVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * BOM 主表 bas_bom 数据访问。
 */
@Mapper
public interface BomMapper {

    List<BomVO> selectBomList(BomQueryDTO query);

    BomVO selectBomVoById(@Param("bomId") Long bomId);

    List<BomVO> selectOptions(@Param("productId") Long productId, @Param("status") Integer status);

    BasBom selectById(@Param("bomId") Long bomId);

    int countByCode(@Param("bomCode") String bomCode, @Param("excludeId") Long excludeId);

    int countByProductVersion(@Param("productId") Long productId, @Param("version") String version,
                              @Param("excludeId") Long excludeId);

    int insert(BasBom bom);

    int update(BasBom bom);

    int updateStatus(@Param("bomId") Long bomId, @Param("status") Integer status,
                     @Param("updateBy") String updateBy, @Param("updateTime") LocalDateTime updateTime);

    int disableOthers(@Param("productId") Long productId, @Param("excludeBomId") Long excludeBomId,
                      @Param("updateBy") String updateBy, @Param("updateTime") LocalDateTime updateTime);

    int deleteById(@Param("bomId") Long bomId);

    int countWorkOrderRef(@Param("bomId") Long bomId);
}