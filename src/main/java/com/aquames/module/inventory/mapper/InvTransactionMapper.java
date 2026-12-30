package com.aquames.module.inventory.mapper;

import com.aquames.module.inventory.dto.TransactionQueryDTO;
import com.aquames.module.inventory.entity.InvTransaction;
import com.aquames.module.inventory.vo.InvTransactionVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 库存流水表 inv_transaction 数据访问。
 */
@Mapper
public interface InvTransactionMapper {

    List<InvTransactionVO> selectTransactionList(TransactionQueryDTO query);

    List<InvTransactionVO> selectTransactionExportList(TransactionQueryDTO query);

    String selectMaxTransNoByPrefix(@Param("prefix") String prefix);

    int insert(InvTransaction transaction);
}