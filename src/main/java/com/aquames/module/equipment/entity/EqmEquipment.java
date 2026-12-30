package com.aquames.module.equipment.entity;

import com.aquames.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 设备台账实体，对应表 eqm_equipment。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class EqmEquipment extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long equipmentId;
    private String equipmentCode;
    private String equipmentName;
    /** PAD、电子秤、条码打印机、扫码枪、读卡器等 */
    private String equipmentType;
    private String spec;
    /** 安装位置ID（工位） */
    private Long orgId;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate purchaseDate;

    /** 0 正常 / 1 维修中 / 2 保养中 / 3 停用 / 4 报废 */
    private Integer status;
    private String remark;
}