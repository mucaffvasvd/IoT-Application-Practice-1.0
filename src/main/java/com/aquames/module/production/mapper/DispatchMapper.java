package com.aquames.module.production.mapper;

import com.aquames.module.production.dto.DispatchQueryDTO;
import com.aquames.module.production.entity.Dispatch;
import com.aquames.module.production.vo.DispatchVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 派工任务表 prod_dispatch 数据访问。
 */
@Mapper
public interface DispatchMapper {

    List<DispatchVO> selectDispatchList(DispatchQueryDTO query);

    DispatchVO selectDispatchVoById(@Param("dispatchId") Long dispatchId);

    Dispatch selectById(@Param("dispatchId") Long dispatchId);

    int insert(Dispatch dispatch);

    int update(Dispatch dispatch);

    /** 同一工单工序未取消派工的计划数量合计（修改时排除自身） */
    BigDecimal sumActivePlanQty(@Param("wopId") Long wopId, @Param("excludeDispatchId") Long excludeDispatchId);

    int markRunningByWopId(@Param("wopId") Long wopId, @Param("updateBy") String updateBy,
                           @Param("updateTime") LocalDateTime updateTime);

    int completeByWopId(@Param("wopId") Long wopId, @Param("updateBy") String updateBy,
                        @Param("updateTime") LocalDateTime updateTime);

    int reopenCompletedByWopId(@Param("wopId") Long wopId, @Param("updateBy") String updateBy,
                               @Param("updateTime") LocalDateTime updateTime);
}
