package com.aquames.module.process.vo;

import com.aquames.module.process.entity.PrcRouteProcess;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 路线工序列表视图：路线工序 + 路线/产品/工序信息。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RouteProcessVO extends PrcRouteProcess {

    private static final long serialVersionUID = 2L;

    private String routeCode;
    private String routeName;
    private Integer routeStatus;
    private Long productId;
    private String productCode;
    private String productName;
    private String processCode;
    private String processName;
    private BigDecimal processStdHours;
    private Integer processIsQc;
}