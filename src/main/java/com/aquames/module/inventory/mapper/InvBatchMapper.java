package com.aquames.module.inventory.mapper;

import com.aquames.module.inventory.dto.BatchQueryDTO;
import com.aquames.module.inventory.entity.InvBatch;
import com.aquames.module.inventory.vo.InvBatchVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 库存批次表 inv_batch 数据访问。
 */
@Mapper
public interface InvBatchMapper {

    List<InvBatchVO> selectBatchList(BatchQueryDTO query);

    InvBatchVO selectBatchVoById(@Param("batchId") Long batchId);

    InvBatch selectById(@Param("batchId") Long batchId);

    int countByBatchNo(@Param("batchNo") String batchNo);

    String selectMaxBatchNoByPrefix(@Param("prefix") String prefix);

    int insert(InvBatch batch);

    int update(InvBatch batch);
}