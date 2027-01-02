package com.aquames.module.dashboard.mapper;

import com.aquames.module.dashboard.vo.ActivityVO;
import com.aquames.module.dashboard.vo.NameValueVO;
import com.aquames.module.dashboard.vo.TrendPointVO;
import lombok.Data;
import org.apache.ibatis.annotations.Mapper;

import java.math.BigDecimal;
import java.util.List;

/**
 * 生产指挥台只读聚合查询（复用业务表与 5 个统计视图）。
 */
@Mapper
public interface DashboardMapper {

    WorkOrderStatsRow selectWorkOrderStats();

    ReportStatsRow selectReportStats();

    DefectStatsRow selectDefectStats();

    AbnormalStatsRow selectAbnormalStats();

    DefectViewStatsRow selectDefectViewStats();

    StockStatsRow selectStockStats();

    EquipmentStatsRow selectEquipmentStats();

    ProcessStatsRow selectProcessStats();

    List<TrendPointVO> selectReportTrend();

    List<NameValueVO> selectWoStatusDist();

    List<NameValueVO> selectDefectTypeDist();

    List<ActivityVO> selectRecentActivity();

    @Data
    class WorkOrderStatsRow {
        private Long totalCount;
        private Long producingCount;
        private Long completedCount;
        private Long draftCount;
        private BigDecimal avgProgress;
    }

    @Data
    class ReportStatsRow {
        private Long reportCount;
        private Long totalPieces;
        private Long goodPieces;
        private Long defectPieces;
        private BigDecimal yieldRate;
    }

    @Data
    class DefectStatsRow {
        private Long pendingCount;
        private Long recordCount;
        private BigDecimal totalQty;
    }

    @Data
    class AbnormalStatsRow {
        private Long pendingCount;
        private Long openCount;
        private Long totalCount;
    }

    @Data
    class DefectViewStatsRow {
        private BigDecimal totalQty;
        private Long recordCount;
        private Long woCount;
    }

    @Data
    class StockStatsRow {
        private Long materialCount;
        private Long lowStockCount;
        private Long normalCount;
    }

    @Data
    class EquipmentStatsRow {
        private Long equipmentCount;
        private Long pendingFaultCount;
        private Long activeFaultCount;
        private Long duePlanCount;
        private Long activePlanCount;
    }

    @Data
    class ProcessStatsRow {
        private Long processCount;
        private Long enabledRouteCount;
        private Long routeCount;
        private Long materialCount;
        private Long enabledBomCount;
    }
}
