package com.aquames.module.statistics.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 公开成品追溯页数据（已脱敏：不包含客户、员工姓名、内部备注、违规明细与内部主键）。
 */
@Data
public class PublicTraceVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String productCode;
    private String productName;
    private String batchNo;
    private String routeName;
    private Integer woStatus;
    private String woStatusLabel;

    private String qualityStatusText;
    private String qualityStatusTone;

    private BigDecimal planQty;
    private BigDecimal finishedQty;
    private BigDecimal qualifiedQty;
    private Integer totalPieces;
    private Integer goodPieces;
    private Integer defectPieces;
    private BigDecimal yieldRate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime publishedTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime firstStartTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastEndTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime generatedAt;

    private int abnormalCount;
    private int abnormalOpenCount;
    private int violationCount;
    private int defectPendingCount;

    private List<ProcessItem> processes = new ArrayList<>();
    private List<MaterialItem> materials = new ArrayList<>();
    private List<ReportItem> reports = new ArrayList<>();
    private List<EquipmentItem> equipment = new ArrayList<>();
    private List<DefectItem> defects = new ArrayList<>();

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static String fmt(LocalDateTime time) {
        return time == null ? "-" : FMT.format(time);
    }

    public String getPublishedText() {
        return fmt(publishedTime);
    }

    public String getFirstStartText() {
        return fmt(firstStartTime);
    }

    public String getLastEndText() {
        return fmt(lastEndTime);
    }

    public String getGeneratedText() {
        return fmt(generatedAt);
    }

    @Data
    public static class ProcessItem implements Serializable {
        private static final long serialVersionUID = 1L;
        private Integer seqNo;
        private String processName;
        private String statusLabel;
        private BigDecimal finishQty;
        private BigDecimal goodQty;
        private BigDecimal defectQty;
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime startTime;
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime endTime;

        public String getStartText() {
            return fmt(startTime);
        }

        public String getEndText() {
            return fmt(endTime);
        }
    }

    @Data
    public static class MaterialItem implements Serializable {
        private static final long serialVersionUID = 1L;
        private String materialCode;
        private String materialName;
        private String batchNo;
        private BigDecimal qtyUsed;
        private String unit;
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime transTime;

        public String getTransText() {
            return fmt(transTime);
        }
    }

    @Data
    public static class ReportItem implements Serializable {
        private static final long serialVersionUID = 1L;
        private String processName;
        private String stationName;
        private Integer totalPieces;
        private Integer goodPieces;
        private Integer defectPieces;
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime reportTime;

        public String getReportText() {
            return fmt(reportTime);
        }
    }

    @Data
    public static class EquipmentItem implements Serializable {
        private static final long serialVersionUID = 1L;
        private Integer seqNo;
        private String processName;
        private String stationName;
        private String equipmentCode;
        private String equipmentName;
    }

    @Data
    public static class DefectItem implements Serializable {
        private static final long serialVersionUID = 1L;
        private String defectType;
        private String processName;
        private BigDecimal defectQty;
        private String handleStatusLabel;
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime reportTime;

        public String getReportText() {
            return fmt(reportTime);
        }
    }
}
