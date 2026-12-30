package com.aquames.module.system.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户表单“所属组织”下拉选项（读取 bas_organization，W08 组织模块完成后可复用其树接口）。
 */
@Data
public class OrgOptionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long orgId;
    private Long parentId;
    private String ancestors;
    private String orgName;
    private Integer orgType;
}
