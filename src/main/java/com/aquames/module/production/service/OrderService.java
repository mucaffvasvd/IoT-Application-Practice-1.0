package com.aquames.module.production.service;

import com.aquames.common.PageResult;
import com.aquames.module.production.dto.OrderQueryDTO;
import com.aquames.module.production.dto.OrderSaveDTO;
import com.aquames.module.production.vo.OrderImportResultVO;
import com.aquames.module.production.vo.OrderVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 模拟订单服务。
 */
public interface OrderService {

    PageResult<OrderVO> page(OrderQueryDTO query);

    List<OrderVO> options();

    OrderVO getById(Long orderId);

    void add(OrderSaveDTO dto);

    void update(OrderSaveDTO dto);

    /** 取消订单（状态置为已取消），仅待下工单且无工单引用的订单可取消 */
    void cancel(Long orderId);

    /** 从 CSV 或 JSON 文件导入订单，返回成功/失败统计及失败原因 */
    OrderImportResultVO importOrders(MultipartFile file);
}
