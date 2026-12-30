package com.aquames.module.process.entity;

import com.aquames.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 工艺路线实体，对应表 prc_route。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PrcRoute extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long routeId;
    private String routeCode;
    private String routeName;
    private Long productId;
    private String version;
    /** 0 草稿 / 1 启用 / 2 停用 */
    private Integer status;
    private String remark;
}