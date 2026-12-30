package com.aquames.module.inventory.mapper;

import com.aquames.module.inventory.dto.BatchQueryDTO;
import com.aquames.module.inventory.entity.InvBatch;
import com.aquames.module.inventory.vo.InvBatchVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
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

    /** 查询某物料可用于 FIFO 出库的批次（合格、未过期、有可用量），按入库时间与批次ID升序并加行锁 */
    List<InvBatch> selectAvailableFifoForUpdate(@Param("materialId") Long materialId);

    BigDecimal sumAvailable(@Param("materialId") Long materialId);

    /** 条件扣减可用数量，库存不足或并发变化时影响行数为 0 */
    int deductAvailable(@Param("batchId") Long batchId, @Param("qty") BigDecimal qty,
                        @Param("updateBy") String updateBy,
                        @Param("updateTime") java.time.LocalDateTime updateTime);

    int insert(InvBatch batch);

    int update(InvBatch batch);
}