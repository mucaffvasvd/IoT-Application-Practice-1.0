package com.aquames.module.dashboard.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 角色化快捷入口。
 */
@Data
public class QuickActionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String label;
    private String desc;
    private String icon;
    private String url;
    private String tone;
}
