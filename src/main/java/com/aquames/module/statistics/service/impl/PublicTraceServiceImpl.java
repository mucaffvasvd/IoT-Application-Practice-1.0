package com.aquames.module.statistics.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.module.statistics.mapper.PublicTraceMapper;
import com.aquames.module.statistics.service.PublicTraceService;
import com.aquames.module.statistics.service.StatisticsService;
import com.aquames.module.statistics.vo.PublicTraceVO;
import com.aquames.module.statistics.vo.WorkOrderTraceVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 公开成品追溯服务实现：内部复用完整工单追溯结果，再按“消费者/评审可见”的白名单字段重新组装，
 * 确保客户名称、员工姓名、内部备注、违规明细、内部主键不会出现在公开页面。
 */
@Service
public class PublicTraceServiceImpl implements PublicTraceService {

    private final StatisticsService statisticsService;
    private final PublicTraceMapper publicTraceMapper;

    public PublicTraceServiceImpl(StatisticsService statisticsService, PublicTraceMapper publicTraceMapper) {
        this.statisticsService = statisticsService;
        this.publicTraceMapper = publicTraceMapper;
    }

    @Override
    public PublicTraceVO loadPublicTrace(String woNo) {
        WorkOrderTraceVO trace = statisticsService.traceWorkOrder(woNo);
        PublicTraceVO vo = new PublicTraceVO();
        vo.setProductCode(trace.getProductCode());
        vo.setProductName(trace.getProductName());
        vo.setBatchNo(trace.getWoNo());
        vo.setRouteName(trace.getRouteName());
        vo.setWoStatus(trace.getWoStatus());
        vo.setWoStatusLabel(woStatusLabel(trace.getWoStatus()));
        vo.setPlanQty(trace.getPlanQty());
        vo.setFinishedQty(trace.getFinishedQty());
        vo.setQualifiedQty(trace.getQualifiedQty());
        vo.setPublishedTime(trace.getPublishedTime());
        vo.setGeneratedAt(LocalDateTime.now());

        int totalPieces = 0;
        int goodPieces = 0;
        int defectPieces = 0;
        LocalDateTime firstStart = null;
        LocalDateTime lastEnd = null;

        for (WorkOrderTraceVO.ProcessTrace p : trace.getProcesses()) {
            PublicTraceVO.ProcessItem item = new PublicTraceVO.ProcessItem();
            item.setSeqNo(p.getSeqNo());
            item.setProcessName(p.getProcessName());
            item.setStatusLabel(processStatusLabel(p.getStatus()));
            item.setFinishQty(p.getFinishQty());
            item.setGoodQty(p.getGoodQty());
            item.setDefectQty(p.getDefectQty());
            item.setStartTime(p.getStartTime());
            item.setEndTime(p.getEndTime());
            vo.getProcesses().add(item);
            if (p.getStartTime() != null && (firstStart == null || p.getStartTime().isBefore(firstStart))) {
                firstStart = p.getStartTime();
            }
            if (p.getEndTime() != null && (lastEnd == null || p.getEndTime().isAfter(lastEnd))) {
                lastEnd = p.getEndTime();
            }
        }
        vo.setFirstStartTime(firstStart != null ? firstStart : trace.getPublishedTime());
        vo.setLastEndTime(lastEnd);

        for (WorkOrderTraceVO.ReportTrace r : trace.getReports()) {
            PublicTraceVO.ReportItem item = new PublicTraceVO.ReportItem();
            item.setProcessName(r.getProcessName());
            item.setStationName(joinStation(r.getStationCode(), r.getStationName()));
            item.setTotalPieces(r.getTotalPieces());
            item.setGoodPieces(r.getGoodPieces());
            item.setDefectPieces(r.getDefectPieces());
            item.setReportTime(r.getReportTime());
            vo.getReports().add(item);
            totalPieces += nvl(r.getTotalPieces());
            goodPieces += nvl(r.getGoodPieces());
            defectPieces += nvl(r.getDefectPieces());
        }
        vo.setTotalPieces(totalPieces);
        vo.setGoodPieces(goodPieces);
        vo.setDefectPieces(defectPieces);
        if (totalPieces > 0) {
            vo.setYieldRate(BigDecimal.valueOf(goodPieces)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(totalPieces), 2, RoundingMode.HALF_UP));
        }

        // 原料/包材批次：优先使用出库领用流水；若工单尚未领料，则展示 BOM 需求作为参考
        for (WorkOrderTraceVO.TransactionTrace t : trace.getTransactions()) {
            if (t.getQtyChange() == null || t.getQtyChange().compareTo(BigDecimal.ZERO) >= 0) {
                continue;
            }
            PublicTraceVO.MaterialItem item = new PublicTraceVO.MaterialItem();
            item.setMaterialCode(t.getMaterialCode());
            item.setMaterialName(t.getMaterialName());
            item.setBatchNo(t.getBatchNo());
            item.setQtyUsed(t.getQtyChange().abs());
            item.setUnit(t.getUnit());
            item.setTransTime(t.getTransTime());
            vo.getMaterials().add(item);
        }
        if (vo.getMaterials().isEmpty()) {
            for (WorkOrderTraceVO.MaterialTrace m : trace.getMaterials()) {
                PublicTraceVO.MaterialItem item = new PublicTraceVO.MaterialItem();
                item.setMaterialCode(m.getMaterialCode());
                item.setMaterialName(m.getMaterialName());
                item.setBatchNo("待领料");
                item.setQtyUsed(m.getAllocatedQty() != null && m.getAllocatedQty().compareTo(BigDecimal.ZERO) > 0
                        ? m.getAllocatedQty() : m.getRequiredQty());
                item.setUnit(m.getUnit());
                vo.getMaterials().add(item);
            }
        }

        // 设备/工位：按路线工序配置汇总，脱敏后展示
        Map<String, PublicTraceVO.EquipmentItem> equipmentMap = new LinkedHashMap<>();
        for (PublicTraceMapper.ProcessEquipmentRow row : publicTraceMapper.selectProcessEquipment(trace.getWoId())) {
            if (isBlank(row.getStationName()) && isBlank(row.getEquipmentName())) {
                continue;
            }
            String mapKey = row.getSeqNo() + "|" + row.getProcessName() + "|" + row.getStationName()
                    + "|" + row.getEquipmentCode() + "|" + row.getEquipmentName();
            if (equipmentMap.containsKey(mapKey)) {
                continue;
            }
            PublicTraceVO.EquipmentItem item = new PublicTraceVO.EquipmentItem();
            item.setSeqNo(row.getSeqNo());
            item.setProcessName(row.getProcessName());
            item.setStationName(row.getStationName());
            item.setEquipmentCode(row.getEquipmentCode());
            item.setEquipmentName(row.getEquipmentName());
            equipmentMap.put(mapKey, item);
        }
        vo.getEquipment().addAll(equipmentMap.values());

        // 质量记录：仅保留类型、工序、数量、处理状态与时间，不展示责任员工/上报人/备注
        for (WorkOrderTraceVO.DefectTrace d : trace.getDefects()) {
            PublicTraceVO.DefectItem item = new PublicTraceVO.DefectItem();
            item.setDefectType(d.getDefectType());
            item.setProcessName(d.getProcessName());
            item.setDefectQty(d.getDefectQty());
            item.setHandleStatusLabel(defectStatusLabel(d.getHandleStatus()));
            item.setReportTime(d.getReportTime());
            vo.getDefects().add(item);
            if (d.getHandleStatus() != null && d.getHandleStatus() == 0) {
                vo.setDefectPendingCount(vo.getDefectPendingCount() + 1);
            }
        }
        vo.setAbnormalCount(trace.getAbnormals().size());
        for (WorkOrderTraceVO.AbnormalTrace a : trace.getAbnormals()) {
            if (a.getHandleStatus() == null || a.getHandleStatus() != 2) {
                vo.setAbnormalOpenCount(vo.getAbnormalOpenCount() + 1);
            }
        }
        vo.setViolationCount(trace.getViolations().size());

        if (vo.getAbnormalOpenCount() > 0 || vo.getDefectPendingCount() > 0) {
            vo.setQualityStatusText("存在待处理质量事项");
            vo.setQualityStatusTone("warning");
        } else if (trace.getWoStatus() != null && (trace.getWoStatus() == 3 || trace.getWoStatus() == 4)) {
            vo.setQualityStatusText("已完工 · 质量记录完整");
            vo.setQualityStatusTone("success");
        } else {
            vo.setQualityStatusText("生产中 · 记录持续更新");
            vo.setQualityStatusTone("info");
        }
        return vo;
    }

    private static String joinStation(String code, String name) {
        String c = code == null ? "" : code.trim();
        String n = name == null ? "" : name.trim();
        if (c.isEmpty()) {
            return n.isEmpty() ? "-" : n;
        }
        if (n.isEmpty()) {
            return c;
        }
        return c + " " + n;
    }

    private static String woStatusLabel(Integer status) {
        if (status == null) {
            return "-";
        }
        switch (status) {
            case 0:
                return "草稿";
            case 1:
                return "已发布";
            case 2:
                return "生产中";
            case 3:
                return "已完工";
            case 4:
                return "已关闭";
            default:
                return "未知状态";
        }
    }

    private static String processStatusLabel(Integer status) {
        if (status == null) {
            return "-";
        }
        switch (status) {
            case 0:
                return "未开始";
            case 1:
                return "进行中";
            case 2:
                return "已完成";
            default:
                return "未知状态";
        }
    }

    private static String defectStatusLabel(Integer status) {
        if (status == null) {
            return "-";
        }
        switch (status) {
            case 0:
                return "待处理";
            case 1:
                return "已处理";
            case 2:
                return "已报废";
            default:
                return "未知状态";
        }
    }

    private static int nvl(Integer v) {
        return v == null ? 0 : v;
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
