package com.aquames.module.statistics.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.PageResult;
import com.aquames.module.statistics.dto.DefectSummaryQueryDTO;
import com.aquames.module.statistics.dto.OrderSummaryQueryDTO;
import com.aquames.module.statistics.dto.PerformanceQueryDTO;
import com.aquames.module.statistics.dto.StockQueryDTO;
import com.aquames.module.statistics.dto.WoProgressQueryDTO;
import com.aquames.module.statistics.dto.YieldQueryDTO;
import com.aquames.module.statistics.mapper.StatisticsMapper;
import com.aquames.module.statistics.service.StatisticsService;
import com.aquames.module.statistics.vo.BatchTraceVO;
import com.aquames.module.statistics.vo.DefectStatsVO;
import com.aquames.module.statistics.vo.DefectSummaryVO;
import com.aquames.module.statistics.vo.MaterialStockVO;
import com.aquames.module.statistics.vo.OrderStatsVO;
import com.aquames.module.statistics.vo.OrderSummaryVO;
import com.aquames.module.statistics.vo.PerformanceResultVO;
import com.aquames.module.statistics.vo.PerformanceSummaryVO;
import com.aquames.module.statistics.vo.PerformanceVO;
import com.aquames.module.statistics.vo.StockSummaryVO;
import com.aquames.module.statistics.vo.WoProgressSummaryVO;
import com.aquames.module.statistics.vo.WoProgressVO;
import com.aquames.module.statistics.vo.WorkOrderTraceVO;
import com.aquames.module.statistics.vo.YieldVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;

/**
 * 统计与追溯服务实现。统计列表统一经 5 个视图读取；追溯与绩效为只读汇总查询。
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {

    private static final DateTimeFormatter STRICT_DATE = DateTimeFormatter.ofPattern("uuuu-MM-dd")
            .withResolverStyle(ResolverStyle.STRICT);

    private final StatisticsMapper statisticsMapper;

    public StatisticsServiceImpl(StatisticsMapper statisticsMapper) {
        this.statisticsMapper = statisticsMapper;
    }

    @Override
    public List<YieldVO> queryYield(YieldQueryDTO query) {
        query.setStartDate(trimToNull(query.getStartDate()));
        query.setEndDate(trimToNull(query.getEndDate()));
        validateDateRange(query.getStartDate(), query.getEndDate());
        List<YieldVO> list = statisticsMapper.selectYieldList(query);
        return list == null ? new ArrayList<>() : list;
    }

    @Override
    public PageResult<WoProgressVO> pageWoProgress(WoProgressQueryDTO query) {
        normalizeWoProgressQuery(query);
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<WoProgressVO> list = statisticsMapper.selectWoProgressList(query);
        PageInfo<WoProgressVO> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    public WoProgressSummaryVO summaryWoProgress(WoProgressQueryDTO query) {
        normalizeWoProgressQuery(query);
        return statisticsMapper.selectWoProgressSummary(query);
    }

    @Override
    public PageResult<MaterialStockVO> pageMaterialStock(StockQueryDTO query) {
        normalizeStockQuery(query);
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<MaterialStockVO> list = statisticsMapper.selectMaterialStockList(query);
        PageInfo<MaterialStockVO> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    public StockSummaryVO summaryMaterialStock(StockQueryDTO query) {
        normalizeStockQuery(query);
        return statisticsMapper.selectMaterialStockSummary(query);
    }

    @Override
    public PageResult<OrderSummaryVO> pageOrderSummary(OrderSummaryQueryDTO query) {
        normalizeOrderSummaryQuery(query);
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<OrderSummaryVO> list = statisticsMapper.selectOrderSummaryList(query);
        PageInfo<OrderSummaryVO> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    public OrderStatsVO summaryOrderSummary(OrderSummaryQueryDTO query) {
        normalizeOrderSummaryQuery(query);
        return statisticsMapper.selectOrderSummaryStats(query);
    }

    @Override
    public PageResult<DefectSummaryVO> pageDefectSummary(DefectSummaryQueryDTO query) {
        normalizeDefectSummaryQuery(query);
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<DefectSummaryVO> list = statisticsMapper.selectDefectSummaryList(query);
        PageInfo<DefectSummaryVO> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    public DefectStatsVO summaryDefectSummary(DefectSummaryQueryDTO query) {
        normalizeDefectSummaryQuery(query);
        return statisticsMapper.selectDefectSummaryStats(query);
    }

    @Override
    public PerformanceResultVO queryPerformance(PerformanceQueryDTO query) {
        query.setStartDate(trimToNull(query.getStartDate()));
        query.setEndDate(trimToNull(query.getEndDate()));
        query.setEmpKeyword(trimToNull(query.getEmpKeyword()));
        validateDateRange(query.getStartDate(), query.getEndDate());

        List<PerformanceVO> rows = statisticsMapper.selectPerformanceList(query);
        if (rows == null) {
            rows = new ArrayList<>();
        }
        PerformanceSummaryVO summary = new PerformanceSummaryVO();
        summary.setEmpCount(rows.size());
        summary.setWorkingCount(0);
        summary.setTotalHours(BigDecimal.ZERO);
        summary.setTotalPieces(0L);
        summary.setGoodPieces(0L);
        summary.setDefectPieces(0L);
        summary.setDefectQty(BigDecimal.ZERO);

        for (PerformanceVO vo : rows) {
            if (vo.getTotalPieces() == null) {
                vo.setTotalPieces(0L);
            }
            if (vo.getGoodPieces() == null) {
                vo.setGoodPieces(0L);
            }
            if (vo.getDefectPieces() == null) {
                vo.setDefectPieces(0L);
            }
            if (vo.getDefectQty() == null) {
                vo.setDefectQty(BigDecimal.ZERO);
            }
            if (vo.getAttendanceHours() == null) {
                vo.setAttendanceHours(BigDecimal.ZERO);
            }
            vo.setAttendanceHours(vo.getAttendanceHours().setScale(2, RoundingMode.HALF_UP));
            if (vo.getAttendanceCount() == null) {
                vo.setAttendanceCount(0);
            }
            if (vo.getWorkingCount() == null) {
                vo.setWorkingCount(0);
            }
            if (vo.getTotalPieces() > 0) {
                vo.setYieldRate(BigDecimal.valueOf(vo.getGoodPieces())
                        .multiply(BigDecimal.valueOf(100))
                        .divide(BigDecimal.valueOf(vo.getTotalPieces()), 2, RoundingMode.HALF_UP));
            } else {
                vo.setYieldRate(null);
            }

            summary.setWorkingCount(summary.getWorkingCount() + vo.getWorkingCount());
            summary.setTotalHours(summary.getTotalHours().add(vo.getAttendanceHours()));
            summary.setTotalPieces(summary.getTotalPieces() + vo.getTotalPieces());
            summary.setGoodPieces(summary.getGoodPieces() + vo.getGoodPieces());
            summary.setDefectPieces(summary.getDefectPieces() + vo.getDefectPieces());
            summary.setDefectQty(summary.getDefectQty().add(vo.getDefectQty()));
        }
        summary.setTotalHours(summary.getTotalHours().setScale(2, RoundingMode.HALF_UP));
        summary.setDefectQty(summary.getDefectQty().setScale(2, RoundingMode.HALF_UP));
        if (summary.getTotalPieces() > 0) {
            summary.setAvgYield(BigDecimal.valueOf(summary.getGoodPieces())
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(summary.getTotalPieces()), 2, RoundingMode.HALF_UP));
        } else {
            summary.setAvgYield(null);
        }

        PerformanceResultVO result = new PerformanceResultVO();
        result.setSummary(summary);
        result.setList(rows);
        return result;
    }

    @Override
    public WorkOrderTraceVO traceWorkOrder(String woNo) {
        String no = trimToNull(woNo);
        if (no == null) {
            throw new BusinessException("请输入工单号");
        }
        WorkOrderTraceVO vo = statisticsMapper.selectWorkOrderTrace(no);
        if (vo == null) {
            throw new BusinessException("未找到工单：" + no);
        }
        vo.setMaterials(statisticsMapper.selectTraceMaterials(vo.getWoId()));
        vo.setTransactions(statisticsMapper.selectTraceTransactions(vo.getWoNo()));
        vo.setProcesses(statisticsMapper.selectTraceProcesses(vo.getWoId()));
        vo.setReports(statisticsMapper.selectTraceReports(vo.getWoId()));
        vo.setDefects(statisticsMapper.selectTraceDefects(vo.getWoId()));
        vo.setAbnormals(statisticsMapper.selectTraceAbnormals(vo.getWoId()));
        vo.setViolations(statisticsMapper.selectTraceViolations(vo.getWoId()));
        return vo;
    }

    @Override
    public BatchTraceVO traceBatch(String batchNo) {
        String no = trimToNull(batchNo);
        if (no == null) {
            throw new BusinessException("请输入批次号");
        }
        BatchTraceVO vo = statisticsMapper.selectBatchTrace(no);
        if (vo == null) {
            throw new BusinessException("未找到批次：" + no);
        }
        vo.setTransactions(statisticsMapper.selectBatchTransactions(vo.getBatchId()));
        vo.setRelatedWorkOrders(statisticsMapper.selectBatchWorkOrders(vo.getBatchId()));
        return vo;
    }

    /* ---------------- 内部工具 ---------------- */

    private void normalizeWoProgressQuery(WoProgressQueryDTO query) {
        query.setWoNo(trimToNull(query.getWoNo()));
        query.setOrderNo(trimToNull(query.getOrderNo()));
        query.setProductName(trimToNull(query.getProductName()));
    }

    private void normalizeStockQuery(StockQueryDTO query) {
        query.setKeyword(trimToNull(query.getKeyword()));
        String flag = trimToNull(query.getStockFlag());
        if (flag != null && !"正常".equals(flag) && !"低于安全库存".equals(flag)) {
            throw new BusinessException("库存状态只能为“正常”或“低于安全库存”");
        }
        query.setStockFlag(flag);
    }

    private void normalizeOrderSummaryQuery(OrderSummaryQueryDTO query) {
        query.setOrderNo(trimToNull(query.getOrderNo()));
        query.setProductName(trimToNull(query.getProductName()));
    }

    private void normalizeDefectSummaryQuery(DefectSummaryQueryDTO query) {
        query.setWoNo(trimToNull(query.getWoNo()));
        query.setProductName(trimToNull(query.getProductName()));
        query.setProcessName(trimToNull(query.getProcessName()));
        query.setDefectType(trimToNull(query.getDefectType()));
    }

    private void validateDateRange(String start, String end) {
        LocalDate startDate = null;
        LocalDate endDate = null;
        if (start != null) {
            try {
                startDate = LocalDate.parse(start, STRICT_DATE);
            } catch (DateTimeParseException e) {
                throw new BusinessException("开始日期格式应为 yyyy-MM-dd");
            }
        }
        if (end != null) {
            try {
                endDate = LocalDate.parse(end, STRICT_DATE);
            } catch (DateTimeParseException e) {
                throw new BusinessException("结束日期格式应为 yyyy-MM-dd");
            }
        }
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new BusinessException("开始日期不能晚于结束日期");
        }
    }

    private static String trimToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }
}
