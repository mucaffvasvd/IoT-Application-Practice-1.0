package com.aquames.module.quality.vo;

import com.aquames.module.quality.entity.ViolationRecord;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 违规记录列表视图：违规记录 + 工单/产品/工站/员工/记录人。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ViolationVO extends ViolationRecord {

    private static final long serialVersionUID = 2L;

    private String woNo;
    private String productName;
    private String stationCode;
    private String stationName;
    private String empNo;
    private String empName;
    private String recorderName;
}
