package com.aquames.module.process.mapper;

import com.aquames.module.process.dto.RouteQueryDTO;
import com.aquames.module.process.entity.PrcRoute;
import com.aquames.module.process.vo.RouteVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 工艺路线表 prc_route 数据访问。
 */
@Mapper
public interface RouteMapper {

    List<RouteVO> selectRouteList(RouteQueryDTO query);

    RouteVO selectRouteVoById(@Param("routeId") Long routeId);

    List<RouteVO> selectOptions(@Param("status") Integer status);

    PrcRoute selectById(@Param("routeId") Long routeId);

    int countByCode(@Param("routeCode") String routeCode, @Param("excludeId") Long excludeId);

    int countByProductVersion(@Param("productId") Long productId, @Param("version") String version,
                              @Param("excludeId") Long excludeId);

    int insert(PrcRoute route);

    int update(PrcRoute route);

    int updateStatus(@Param("routeId") Long routeId, @Param("status") Integer status,
                     @Param("updateBy") String updateBy, @Param("updateTime") LocalDateTime updateTime);

    int disableOthers(@Param("productId") Long productId, @Param("excludeRouteId") Long excludeRouteId,
                      @Param("updateBy") String updateBy, @Param("updateTime") LocalDateTime updateTime);

    int deleteById(@Param("routeId") Long routeId);

    int countWorkOrderRef(@Param("routeId") Long routeId);
}