package com.aquames.module.equipment.vo;

import com.aquames.module.equipment.entity.EqmEquipment;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 设备台账视图：设备信息 + 安装位置名称。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class EquipmentVO extends EqmEquipment {

    private static final long serialVersionUID = 1L;

    private String orgName;
    private String orgCode;
}