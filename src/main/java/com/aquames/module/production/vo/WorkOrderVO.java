package com.aquames.module.production.vo;

import com.aquames.module.production.entity.WorkOrder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 生产工单列表视图：工单 + 订单/产品/BOM/路线摘要 + 工序进度。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WorkOrderVO extends WorkOrder {

    private static final long serialVersionUID = 2L;

    private String orderNo;
    private String productCode;
    private String productName;
    private String productSpec;
    private String productUnit;
    private String bomCode;
    private String bomName;
    private String routeCode;
    private String routeName;
    private String routeVersion;
    private String bomVersion;
    private Integer processCount;
    private Integer processDone;
    private BigDecimal progressRate;
    private String publishedByName;
}
