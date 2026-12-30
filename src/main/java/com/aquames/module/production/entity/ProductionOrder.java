package com.aquames.module.production.entity;

import com.aquames.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 模拟订单实体，对应表 prod_order。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ProductionOrder extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long orderId;
    private String orderNo;
    private Long productId;
    private BigDecimal qty;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate deliveryDate;

    private String customerName;
    /** 1 手工 / 2 CSV-JSON 导入 / 3 初始化 */
    private Integer source;
    /** 0 待下工单 / 1 已下工单 / 2 生产中 / 3 已完成 / 4 已取消 */
    private Integer orderStatus;
    private String remark;
}
