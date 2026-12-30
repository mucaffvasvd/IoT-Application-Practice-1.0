package com.aquames.module.base.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 物料产品分页查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MaterialQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String materialCode;
    private String materialName;
    private Integer materialType;
    private Integer status;
}