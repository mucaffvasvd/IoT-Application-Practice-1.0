package com.aquames.module.alert.mapper;

import lombok.Data;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 预警规则数据源查询（全部只读）。
 */
@Mapper
public interface AlertMapper {

    List<LowStockRow> selectLowStockRows();

    List<OverdueWoRow> selectOverdueWorkOrders();

    List<MaintenanceDueRow> selectMaintenanceDueRows();

    List<PendingFaultRow> selectPendingFaultRows();

    List<PendingDefectRow> selectPendingDefectRows();

    List<OpenAbnormalRow> selectOpenAbnormalRows();

    List<LoginFailureRow> selectLoginFailureRows(@Param("threshold") int threshold);

    @Data
    class LowStockRow {
        private Long materialId;
        private String materialCode;
        private String materialName;
        private String spec;
        private String unit;
        private BigDecimal safetyStock;
        private BigDecimal totalAvailable;
    }

    @Data
    class OverdueWoRow {
        private Long woId;
        private String woNo;
        private String orderNo;
        private String productName;
        private BigDecimal planQty;
        private BigDecimal finishedQty;
        private BigDecimal progressRate;
        private Integer woStatus;
        private LocalDateTime planEndTime;
    }

    @Data
    class MaintenanceDueRow {
        private Long planId;
        private String planName;
        private LocalDate nextDate;
        private Integer cycleDays;
        private Integer status;
        private String equipmentCode;
        private String equipmentName;
    }

    @Data
    class PendingFaultRow {
        private Long faultId;
        private String faultNo;
        private String faultDesc;
        private Integer severity;
        private LocalDateTime reportTime;
        private Integer status;
        private String equipmentCode;
        private String equipmentName;
    }

    @Data
    class PendingDefectRow {
        private Long defectId;
        private String defectNo;
        private String defectType;
        private BigDecimal defectQty;
        private String handleMethod;
        private Integer handleStatus;
        private LocalDateTime reportTime;
        private String woNo;
        private String processName;
    }

    @Data
    class OpenAbnormalRow {
        private Long abnormalId;
        private String abnormalType;
        private String abnormalDesc;
        private Integer handleStatus;
        private LocalDateTime findTime;
        private String woNo;
        private String processName;
    }

    @Data
    class LoginFailureRow {
        private String operName;
        private String operIp;
        private Integer failCount;
        private LocalDateTime lastTime;
    }
}
