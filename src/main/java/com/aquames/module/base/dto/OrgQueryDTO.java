package com.aquames.module.base.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 组织资源查询参数。
 */
@Data
public class OrgQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String orgName;
    private String orgCode;
    private Integer orgType;
    private Integer status;
}