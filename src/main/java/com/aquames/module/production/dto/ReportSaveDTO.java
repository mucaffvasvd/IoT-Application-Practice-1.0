package com.aquames.module.production.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 生产报工新增参数。
 */
@Data
public class ReportSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "工单不能为空")
    private Long woId;

    @NotNull(message = "工单工序不能为空")
    private Long woProcessId;

    @NotNull(message = "员工不能为空")
    private Long empId;

    @NotNull(message = "工位不能为空")
    private Long stationId;

    @NotNull(message = "总片数不能为空")
    @Min(value = 1, message = "总片数必须大于 0")
    private Integer totalPieces;

    @NotNull(message = "成品片数不能为空")
    @Min(value = 0, message = "成品片数不能小于 0")
    private Integer goodPieces;

    @Min(value = 0, message = "残次片数不能小于 0")
    private Integer defectPieces;

    @DecimalMin(value = "0", message = "重量不能小于 0")
    private BigDecimal weight;

    @Min(value = 0, message = "盘数不能小于 0")
    private Integer palletCount;

    @DecimalMin(value = "0", message = "工时不能小于 0")
    private BigDecimal workHours;

    /** 报工时间，缺省为当前时间；支持 yyyy-MM-dd HH:mm[:ss] 或 ISO 本地时间 */
    private String reportTime;

    @Min(value = 1, message = "报工来源非法")
    @Max(value = 3, message = "报工来源非法")
    private Integer source;

    @Size(max = 500, message = "备注不能超过 500 个字符")
    private String remark;
}
