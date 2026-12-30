package com.aquames.module.production.entity;

import com.aquames.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 上岗记录实体，对应表 prod_attendance。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class Attendance extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long attId;
    private Long empId;
    private String cardNo;
    private Long stationId;
    private Long woId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime onTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime offTime;

    private BigDecimal workHours;
    /** 1 刷卡 / 2 手工 / 3 采集 */
    private Integer source;
    /** 0 在岗 / 1 已下岗 / 2 异常 */
    private Integer status;
    private String remark;
}
