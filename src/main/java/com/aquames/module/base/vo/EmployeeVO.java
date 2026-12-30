package com.aquames.module.base.vo;

import com.aquames.module.base.entity.BasEmployee;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 员工列表视图：员工基本信息 + 所属组织名称 + 默认工位名称。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class EmployeeVO extends BasEmployee {

    private static final long serialVersionUID = 1L;

    private String orgName;
    private String orgCode;
    private String stationCode;
    private String stationName;
}