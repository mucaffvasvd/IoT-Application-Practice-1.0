package com.aquames.module.production.vo;

import com.aquames.module.production.entity.ProductionOrder;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 模拟订单列表视图：订单 + 产品信息 + 关联工单摘要。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OrderVO extends ProductionOrder {

    private static final long serialVersionUID = 2L;

    private String productCode;
    private String productName;
    private String productSpec;
    private String productUnit;
    /** 有效工单数（已发布/生产中/已完工） */
    private Integer activeWoCount;
    /** 未关闭工单数（草稿/已发布/生产中/已完工），用于判断能否再次下工单 */
    private Integer woCount;
    private Long woId;
    private String woNo;
    private Integer woStatus;
}
