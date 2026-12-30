package com.aquames.module.collection.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 采集记录手工补录参数。
 */
@Data
public class CollectRecordAddDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "工位不能为空")
    private Long stationId;

    private Long equipmentId;

    @Min(value = 1, message = "从站地址必须在 1~247 之间")
    @Max(value = 247, message = "从站地址必须在 1~247 之间")
    private Integer slaveId;

    @Min(value = 0, message = "寄存器地址不能为负数")
    private Integer registerAddr;

    @NotNull(message = "采集类型不能为空")
    private Integer collectType;

    @Size(max = 100, message = "原始值不能超过 100 个字符")
    private String rawValue;

    @Size(max = 100, message = "解析值不能超过 100 个字符")
    private String parsedValue;

    /** 采集时间，格式 yyyy-MM-dd HH:mm:ss 或 yyyy-MM-ddTHH:mm；为空取当前时间 */
    private String collectTime;

    @Size(max = 500, message = "备注不能超过 500 个字符")
    private String remark;
}
