package com.aquames.module.equipment.mapper;

import com.aquames.module.equipment.dto.RepairQueryDTO;
import com.aquames.module.equipment.entity.RepairOrder;
import com.aquames.module.equipment.vo.RepairOrderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 设备派工维修表 eqm_repair_order 数据访问。
 */
@Mapper
public interface RepairOrderMapper {

    List<RepairOrderVO> selectRepairList(RepairQueryDTO query);

    RepairOrderVO selectRepairVoById(@Param("repairId") Long repairId);

    RepairOrder selectById(@Param("repairId") Long repairId);

    RepairOrder selectByIdForUpdate(@Param("repairId") Long repairId);

    /** 查询某故障单当前未关闭（0/1/2）的派工单并加行锁 */
    RepairOrder selectActiveByFaultIdForUpdate(@Param("faultId") Long faultId);

    String selectMaxRepairNoByPrefix(@Param("prefix") String prefix);

    int insert(RepairOrder order);

    int updateCloseForReassign(@Param("repairId") Long repairId,
                               @Param("remark") String remark,
                               @Param("updateBy") String updateBy,
                               @Param("updateTime") LocalDateTime updateTime);

    int updateStart(@Param("repairId") Long repairId,
                    @Param("startTime") LocalDateTime startTime,
                    @Param("updateBy") String updateBy,
                    @Param("updateTime") LocalDateTime updateTime);

    int updateFinish(@Param("repairId") Long repairId,
                     @Param("finishTime") LocalDateTime finishTime,
                     @Param("repairMeasure") String repairMeasure,
                     @Param("replacedParts") String replacedParts,
                     @Param("workHours") BigDecimal workHours,
                     @Param("repairResult") String repairResult,
                     @Param("remark") String remark,
                     @Param("updateBy") String updateBy,
                     @Param("updateTime") LocalDateTime updateTime);

    int updateClose(@Param("repairId") Long repairId,
                    @Param("updateBy") String updateBy,
                    @Param("updateTime") LocalDateTime updateTime);
}
