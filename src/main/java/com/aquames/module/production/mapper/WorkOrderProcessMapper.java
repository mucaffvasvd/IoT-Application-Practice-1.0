package com.aquames.module.production.mapper;

import com.aquames.module.production.entity.WorkOrderProcess;
import com.aquames.module.production.vo.WorkOrderProcessVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 工单工序表 prod_wo_process 数据访问。
 */
@Mapper
public interface WorkOrderProcessMapper {

    List<WorkOrderProcessVO> selectByWoId(@Param("woId") Long woId);

    List<WorkOrderProcess> selectEntitiesByWoId(@Param("woId") Long woId);

    WorkOrderProcess selectById(@Param("wopId") Long wopId);

    WorkOrderProcess selectFinalByWoId(@Param("woId") Long woId);

    int countByWoId(@Param("woId") Long woId);

    int deleteByWoId(@Param("woId") Long woId);

    int insertBatch(@Param("list") List<WorkOrderProcess> list);

    /**
     * 报工汇总原子更新：仅 status IN (0,1) 且累计不超过计划数量时更新。
     * 注意：MySQL 单表 UPDATE 赋值按从左到右求值，status/end_time 赋值须位于 finish_qty 之前。
     */
    int updateReportAggregate(@Param("wopId") Long wopId,
                              @Param("addFinish") BigDecimal addFinish,
                              @Param("addGood") BigDecimal addGood,
                              @Param("addDefect") BigDecimal addDefect,
                              @Param("eventTime") LocalDateTime eventTime,
                              @Param("updateBy") String updateBy,
                              @Param("updateTime") LocalDateTime updateTime);

    /** 删除报工后按剩余报工重算工序汇总 */
    int updateAggregates(@Param("wopId") Long wopId,
                         @Param("finishQty") BigDecimal finishQty,
                         @Param("goodQty") BigDecimal goodQty,
                         @Param("defectQty") BigDecimal defectQty,
                         @Param("status") Integer status,
                         @Param("endTime") LocalDateTime endTime,
                         @Param("updateBy") String updateBy,
                         @Param("updateTime") LocalDateTime updateTime);

    /** 开始生产：首次设置 start_time，未开始（0）变为进行中（1） */
    int updateStart(@Param("wopId") Long wopId, @Param("startTime") LocalDateTime startTime,
                    @Param("updateBy") String updateBy, @Param("updateTime") LocalDateTime updateTime);
}
