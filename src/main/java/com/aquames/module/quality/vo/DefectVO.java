package com.aquames.module.quality.vo;

import com.aquames.module.quality.entity.DefectRecord;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 残次品列表视图：残次品 + 工单/产品/工序/责任员工/上报人。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DefectVO extends DefectRecord {

    private static final long serialVersionUID = 2L;

    private String woNo;
    private String productName;
    private String processCode;
    private String processName;
    private String empNo;
    private String empName;
    private String reporterName;
}
