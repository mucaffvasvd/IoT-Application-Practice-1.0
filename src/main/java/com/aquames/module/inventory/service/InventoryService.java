package com.aquames.module.inventory.service;

import com.aquames.common.PageResult;
import com.aquames.module.inventory.dto.BatchAdjustDTO;
import com.aquames.module.inventory.dto.BatchCreateDTO;
import com.aquames.module.inventory.dto.BatchQueryDTO;
import com.aquames.module.inventory.dto.TransactionQueryDTO;
import com.aquames.module.inventory.vo.InvBatchVO;
import com.aquames.module.inventory.vo.InvTransactionVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 库存批次与库存流水服务。
 */
public interface InventoryService {

    PageResult<InvBatchVO> pageBatches(BatchQueryDTO query);

    InvBatchVO getBatch(Long batchId);

    /** 入库登记：生成新批次并写入采购入库流水 */
    void createInbound(BatchCreateDTO dto);

    /** 库存调整：修改可用数量/批次状态，数量有变化时写入库存调整流水 */
    void adjustBatch(BatchAdjustDTO dto);

    PageResult<InvTransactionVO> pageTransactions(TransactionQueryDTO query);

    List<InvTransactionVO> listTransactionsForExport(TransactionQueryDTO query);

    /** 汇总某物料当前可用的合格批次数量（未过期且 status=1） */
    BigDecimal getAvailableQty(Long materialId);

    /**
     * 按 FIFO（入库时间、批次ID升序）锁定批次并扣减库存，写入工单出库流水（biz_type=2，数量为负）。
     * 调用方须处于事务中，并在同一事务内完成工单发布的其他写操作。
     *
     * @param materialId   物料ID
     * @param bizNo        业务单号（工单号）
     * @param requiredQty  需要出库的数量
     * @param operatorName 当前操作账号名
     */
    void allocateFifo(Long materialId, String bizNo, BigDecimal requiredQty, String operatorName);
}