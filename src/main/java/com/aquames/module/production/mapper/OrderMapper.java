package com.aquames.module.production.mapper;

import com.aquames.module.production.dto.OrderQueryDTO;
import com.aquames.module.production.entity.ProductionOrder;
import com.aquames.module.production.vo.OrderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 模拟订单表 prod_order 数据访问。
 */
@Mapper
public interface OrderMapper {

    List<OrderVO> selectOrderList(OrderQueryDTO query);

    /** 待下工单（order_status=0）的订单下拉选项 */
    List<OrderVO> selectOptions();

    OrderVO selectOrderVoById(@Param("orderId") Long orderId);

    ProductionOrder selectById(@Param("orderId") Long orderId);

    ProductionOrder selectByIdForUpdate(@Param("orderId") Long orderId);

    int countByOrderNo(@Param("orderNo") String orderNo, @Param("excludeId") Long excludeId);

    int insert(ProductionOrder order);

    int update(ProductionOrder order);

    int updateStatus(@Param("orderId") Long orderId, @Param("orderStatus") Integer orderStatus,
                     @Param("updateBy") String updateBy, @Param("updateTime") LocalDateTime updateTime);

    int countAllWorkOrderRef(@Param("orderId") Long orderId);
}
