package com.aquames.module.quality.vo;

import com.aquames.module.quality.entity.AbnormalProcess;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 异常工序列表视图：异常工序 + 工单/产品/工序/发现人/处理人。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AbnormalVO extends AbnormalProcess {

    private static final long serialVersionUID = 2L;

    private String woNo;
    private String productName;
    private String processCode;
    private String processName;
    private String finderName;
    private String handlerName;
}
