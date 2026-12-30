package com.aquames.module.collection.vo;

import com.aquames.module.collection.entity.ColRecord;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 采集记录视图：采集记录 + 工位/设备信息。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CollectRecordVO extends ColRecord {

    private static final long serialVersionUID = 2L;

    private String stationCode;
    private String stationName;
    private String equipmentCode;
    private String equipmentName;
}
