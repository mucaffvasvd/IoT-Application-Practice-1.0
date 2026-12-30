package com.aquames.module.production.mapper;

import com.aquames.module.production.dto.WorkOrderQueryDTO;
import com.aquames.module.production.entity.WorkOrder;
import com.aquames.module.production.vo.WorkOrderAbnormalVO;
import com.aquames.module.production.vo.WorkOrderDefectVO;
import com.aquames.module.production.vo.WorkOrderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 生产工单表 prod_work_order 数据访问（含工单质量记录查询）。
 */
@Mapper
public interface WorkOrderMapper {

    List<WorkOrderVO> selectWorkOrderList(WorkOrderQueryDTO query);

    List<WorkOrderVO> selectOptions(@Param("activeOnly") Boolean activeOnly);

    WorkOrderVO selectWorkOrderVoById(@Param("woId") Long woId);

    WorkOrder selectById(@Param("woId") Long woId);

    WorkOrder selectByIdForUpdate(@Param("woId") Long woId);

    int countActiveByOrderId(@Param("orderId") Long orderId, @Param("excludeWoId") Long excludeWoId);

    int countUnclosedByOrderId(@Param("orderId") Long orderId, @Param("excludeWoId") Long excludeWoId);

    int countByWoNo(@Param("woNo") String woNo, @Param("excludeId") Long excludeId);

    String selectMaxWoNoByPrefix(@Param("prefix") String prefix);

    int insert(WorkOrder workOrder);

    int deleteById(@Param("woId") Long woId);

    int updateDraft(WorkOrder workOrder);

    int updateStatus(@Param("woId") Long woId, @Param("woStatus") Integer woStatus,
                     @Param("updateBy") String updateBy, @Param("updateTime") LocalDateTime updateTime);

    int updatePublish(@Param("woId") Long woId, @Param("publishBy") Long publishBy,
                      @Param("publishedTime") LocalDateTime publishedTime,
                      @Param("updateBy") String updateBy, @Param("updateTime") LocalDateTime updateTime);

    int updateProgress(@Param("woId") Long woId, @Param("finishedQty") BigDecimal finishedQty,
                       @Param("qualifiedQty") BigDecimal qualifiedQty,
                       @Param("updateBy") String updateBy, @Param("updateTime") LocalDateTime updateTime);

    List<WorkOrderDefectVO> selectDefectsByWoId(@Param("woId") Long woId);

    List<WorkOrderAbnormalVO> selectAbnormalsByWoId(@Param("woId") Long woId);

    int countUnhandledDefects(@Param("woId") Long woId);

    int countUnclosedAbnormals(@Param("woId") Long woId);

    int countLinkedRefs(@Param("woId") Long woId);
}
