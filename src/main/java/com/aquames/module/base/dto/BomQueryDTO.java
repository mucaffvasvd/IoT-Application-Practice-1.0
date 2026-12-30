package com.aquames.module.base.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * BOM 分页查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BomQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String bomCode;
    private String bomName;
    private String productName;
    private Long productId;
    private Integer status;
}