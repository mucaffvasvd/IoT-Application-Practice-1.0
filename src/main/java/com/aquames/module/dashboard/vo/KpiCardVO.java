package com.aquames.module.dashboard.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 工作台 KPI 卡片（后端按当前用户权限决定是否返回及可跳转页面）。
 */
@Data
public class KpiCardVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String key;
    private String label;
    private String value;
    private String unit;
    private String sub;
    private String icon;
    /** primary / success / warning / danger / info / dark */
    private String tone;
    private String url;
}
