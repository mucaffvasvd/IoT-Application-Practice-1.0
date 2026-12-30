package com.aquames.module.base.entity;

import com.aquames.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 员工实体，对应表 bas_employee。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BasEmployee extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long empId;
    private String empNo;
    private String empName;
    /** 0 未知 / 1 男 / 2 女 */
    private Integer gender;
    private String cardNo;
    private String phone;
    private String post;
    /** 所属组织（产线/车间）ID */
    private Long orgId;
    /** 默认工位ID */
    private Long stationId;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate hireDate;

    /** 0 在职 / 1 离职 */
    private Integer status;
}