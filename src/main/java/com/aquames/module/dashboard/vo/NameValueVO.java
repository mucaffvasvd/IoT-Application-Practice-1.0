package com.aquames.module.dashboard.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 图表名称-数值项。
 */
@Data
public class NameValueVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;
    private BigDecimal value;
}
