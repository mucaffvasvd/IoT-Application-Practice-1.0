package com.aquames.module.collection.entity;

import com.aquames.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 采集记录实体，对应表 col_record。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ColRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long recordId;
    /** 工位ID，引用 bas_organization.org_id（org_type=6 工位） */
    private Long stationId;
    /** 采集设备ID，引用 eqm_equipment.equipment_id，可空 */
    private Long equipmentId;
    /** 从站地址 1~247，可空 */
    private Integer slaveId;
    /** 寄存器地址 ≥0，可空 */
    private Integer registerAddr;
    /** 采集类型：1 卡号 / 2 重量 / 3 盘数 */
    private Integer collectType;
    /** 原始值：寄存器原始十六进制或十进制串 */
    private String rawValue;
    /** 解析值：如 1001 / 2.350 / 12 */
    private String parsedValue;
    /** 解析单位：kg / 盘，卡号为空 */
    private String parsedUnit;
    /** 采集时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime collectTime;
    /** 数据来源：1 Modbus 轮询 / 2 CSV 回放 / 3 手工补录 */
    private Integer source;
    /** 记录状态：0 正常 / 1 解析失败 / 2 已作废 */
    private Integer status;
    private String remark;
}
