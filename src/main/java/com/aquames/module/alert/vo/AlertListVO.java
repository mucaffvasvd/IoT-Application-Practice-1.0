package com.aquames.module.alert.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 预警列表与汇总。
 */
@Data
public class AlertListVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<AlertVO> alerts = new ArrayList<>();
    private AlertSummaryVO summary = new AlertSummaryVO();
}
