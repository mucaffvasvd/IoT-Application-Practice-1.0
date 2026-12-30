package com.aquames.module.base.mapper;

import com.aquames.module.base.entity.BasBomItem;
import com.aquames.module.base.vo.BomItemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * BOM 明细表 bas_bom_item 数据访问。
 */
@Mapper
public interface BomItemMapper {

    List<BomItemVO> selectItemsByBomId(@Param("bomId") Long bomId);

    int countByBomId(@Param("bomId") Long bomId);

    int deleteByBomId(@Param("bomId") Long bomId);

    int insertBatch(@Param("list") List<BasBomItem> list);
}