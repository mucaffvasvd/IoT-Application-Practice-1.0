package com.aquames.module.inventory.service;

import com.aquames.common.PageResult;
import com.aquames.module.inventory.dto.BatchAdjustDTO;
import com.aquames.module.inventory.dto.BatchCreateDTO;
import com.aquames.module.inventory.dto.BatchQueryDTO;
import com.aquames.module.inventory.dto.TransactionQueryDTO;
import com.aquames.module.inventory.vo.InvBatchVO;
import com.aquames.module.inventory.vo.InvTransactionVO;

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
}