package com.aquames.module.production.mapper;

import com.aquames.module.production.dto.ReportQueryDTO;
import com.aquames.module.production.entity.ProductionReport;
import com.aquames.module.production.vo.ReportSumVO;
import com.aquames.module.production.vo.ReportVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 生产报工表 prod_report 数据访问。
 */
@Mapper
public interface ReportMapper {

    List<ReportVO> selectReportList(ReportQueryDTO query);

    ReportVO selectReportVoById(@Param("reportId") Long reportId);

    ProductionReport selectById(@Param("reportId") Long reportId);

    ReportSumVO sumByWoProcessId(@Param("woProcessId") Long woProcessId);

    int insert(ProductionReport report);

    int deleteById(@Param("reportId") Long reportId);
}
