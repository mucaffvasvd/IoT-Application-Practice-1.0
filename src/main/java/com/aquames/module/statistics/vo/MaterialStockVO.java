package com.aquames.module.statistics.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 物料库存汇总行（视图 v_material_stock，仅统计合格且未过期的批次）。
 */
@Data
public class MaterialStockVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long materialId;
    private String materialCode;
    private String materialName;
    private String spec;
    private String unit;
    private BigDecimal safetyStock;
    private Integer batchCount;
    private BigDecimal totalAvailable;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime earliestInTime;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate nearestExpiry;

    /** 正常 / 低于安全库存 */
    private String stockFlag;
}
