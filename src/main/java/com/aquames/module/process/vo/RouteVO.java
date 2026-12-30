package com.aquames.module.process.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 工艺路线视图：路线基本信息 + 产品信息 + 工序数量与工时合计。
 */
@Data
public class RouteVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long routeId;
    private String routeCode;
    private String routeName;
    private Long productId;
    private String productCode;
    private String productName;
    private String productSpec;
    private String productUnit;
    private String version;
    /** 0 草稿 / 1 启用 / 2 停用 */
    private Integer status;
    private String remark;
    private Integer processCount;
    private BigDecimal totalHours;
    private String createBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    private String updateBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}