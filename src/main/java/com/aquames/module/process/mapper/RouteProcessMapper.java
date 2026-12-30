package com.aquames.module.process.mapper;

import com.aquames.module.process.dto.RouteProcessQueryDTO;
import com.aquames.module.process.entity.PrcRouteProcess;
import com.aquames.module.process.vo.RouteProcessVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 路线工序表 prc_route_process 数据访问。
 */
@Mapper
public interface RouteProcessMapper {

    List<RouteProcessVO> selectRouteProcessList(RouteProcessQueryDTO query);

    PrcRouteProcess selectById(@Param("rpId") Long rpId);

    int countByRouteAndProcess(@Param("routeId") Long routeId, @Param("processId") Long processId,
                               @Param("excludeRpId") Long excludeRpId);

    int countByRouteAndSeq(@Param("routeId") Long routeId, @Param("seqNo") Integer seqNo,
                           @Param("excludeRpId") Long excludeRpId);

    int countByRouteId(@Param("routeId") Long routeId);

    int countDisabledProcessByRouteId(@Param("routeId") Long routeId);

    int insert(PrcRouteProcess routeProcess);

    int update(PrcRouteProcess routeProcess);

    int deleteById(@Param("rpId") Long rpId);

    int deleteByRouteId(@Param("routeId") Long routeId);
}