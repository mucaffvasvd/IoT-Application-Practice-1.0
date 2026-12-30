package com.aquames.module.base.entity;

import com.aquames.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 组织资源实体，对应表 bas_organization（企业—工厂—车间—产线—工站—工位六级树）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BasOrganization extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long orgId;
    private Long parentId;
    /** 祖级路径，如 0,1,2 */
    private String ancestors;
    private String orgCode;
    private String orgName;
    /** 1 企业 / 2 工厂 / 3 车间 / 4 产线 / 5 工站 / 6 工位 */
    private Integer orgType;
    private Integer orderNum;
    private String leader;
    private String phone;
    /** 0 正常 / 1 停用 */
    private Integer status;
}