package com.aquames.module.base.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * BOM 主表视图（含产品信息与明细列表）。
 */
@Data
public class BomVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long bomId;
    private String bomCode;
    private String bomName;
    private Long productId;
    private String productCode;
    private String productName;
    private String productSpec;
    private String productUnit;
    private String version;
    /** 0 草稿 / 1 启用 / 2 停用 */
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveDate;

    private String remark;
    private Integer itemCount;
    private String createBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    private String updateBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    private List<BomItemVO> items = new ArrayList<>();
}