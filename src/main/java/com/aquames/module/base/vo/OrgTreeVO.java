package com.aquames.module.base.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 组织资源树节点。
 */
@Data
public class OrgTreeVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long orgId;
    private Long parentId;
    private String ancestors;
    private String orgCode;
    private String orgName;
    private Integer orgType;
    private Integer orderNum;
    private String leader;
    private String phone;
    private Integer status;
    private List<OrgTreeVO> children = new ArrayList<>();
}