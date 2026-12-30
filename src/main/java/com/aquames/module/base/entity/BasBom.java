package com.aquames.module.base.entity;

import com.aquames.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * BOM 主表实体，对应表 bas_bom。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BasBom extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long bomId;
    private String bomCode;
    private String bomName;
    private Long productId;
    private String version;
    /** 0 草稿 / 1 启用 / 2 停用 */
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveDate;

    private String remark;
}