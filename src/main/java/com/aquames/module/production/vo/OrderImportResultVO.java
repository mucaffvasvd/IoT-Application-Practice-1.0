package com.aquames.module.production.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单 CSV/JSON 导入结果。
 */
@Data
public class OrderImportResultVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int total;
    private int successCount;
    private int failCount;
    private List<String> errors = new ArrayList<>();
}
