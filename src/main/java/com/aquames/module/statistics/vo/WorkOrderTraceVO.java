package com.aquames.module.statistics.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 工单质量追溯结果（FR-34）：工单基本信息 + BOM 物料需求 + 出库批次 + 工序进度 + 报工 + 质检/异常/违规记录。
 */
@Data
public class WorkOrderTraceVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long woId;
    private String woNo;
    private Long orderId;
    private String orderNo;
    private String customerName;
    private Long productId;
    private String productCode;
    private String productName;
    private Long bomId;
    private String bomCode;
    private String bomName;
    private Long routeId;
    private String routeCode;
    private String routeName;
    private BigDecimal planQty;
    private BigDecimal finishedQty;
    private BigDecimal qualifiedQty;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime planStartTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime planEndTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime publishedTime;

    private Integer woStatus;
    private String remark;

    private List<MaterialTrace> materials = new ArrayList<>();
    private List<TransactionTrace> transactions = new ArrayList<>();
    private List<ProcessTrace> processes = new ArrayList<>();
    private List<ReportTrace> reports = new ArrayList<>();
    private List<DefectTrace> defects = new ArrayList<>();
    private List<AbnormalTrace> abnormals = new ArrayList<>();
    private List<ViolationTrace> violations = new ArrayList<>();

    @Data
    public static class MaterialTrace implements Serializable {
        private static final long serialVersionUID = 1L;
        private Long materialId;
        private String materialCode;
        private String materialName;
        private String unit;
        private BigDecimal requiredQty;
        private BigDecimal allocatedQty;
        private Integer status;
    }

    @Data
    public static class TransactionTrace implements Serializable {
        private static final long serialVersionUID = 1L;
        private String transNo;
        private String batchNo;
        private String materialCode;
        private String materialName;
        private String unit;
        private BigDecimal qtyChange;
        private BigDecimal qtyBalance;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime transTime;

        private String remark;
    }

    @Data
    public static class ProcessTrace implements Serializable {
        private static final long serialVersionUID = 1L;
        private Long wopId;
        private Integer seqNo;
        private Long processId;
        private String processCode;
        private String processName;
        private BigDecimal planQty;
        private BigDecimal finishQty;
        private BigDecimal goodQty;
        private BigDecimal defectQty;
        private Integer status;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime startTime;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime endTime;
    }

    @Data
    public static class ReportTrace implements Serializable {
        private static final long serialVersionUID = 1L;
        private Long reportId;
        private String processName;
        private String empNo;
        private String empName;
        private String stationCode;
        private String stationName;
        private Integer totalPieces;
        private Integer goodPieces;
        private Integer defectPieces;
        private BigDecimal workHours;
        private Integer source;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime reportTime;

        private String remark;
    }

    @Data
    public static class DefectTrace implements Serializable {
        private static final long serialVersionUID = 1L;
        private String defectNo;
        private String defectType;
        private String processName;
        private String empNo;
        private String empName;
        private BigDecimal defectQty;
        private String handleMethod;
        private Integer handleStatus;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime reportTime;

        private String remark;
    }

    @Data
    public static class AbnormalTrace implements Serializable {
        private static final long serialVersionUID = 1L;
        private Long abnormalId;
        private String abnormalType;
        private String processName;
        private String abnormalDesc;
        private String finderName;
        private String handlerName;
        private Integer handleStatus;
        private String handleResult;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime findTime;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime closeTime;
    }

    @Data
    public static class ViolationTrace implements Serializable {
        private static final long serialVersionUID = 1L;
        private Long violationId;
        private String violationType;
        private String violationDesc;
        private String stationName;
        private String empName;
        private String recorderName;
        private String handleResult;
        private Integer status;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime violationTime;
    }
}
