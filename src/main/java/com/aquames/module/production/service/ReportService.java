package com.aquames.module.production.service;

import com.aquames.common.PageResult;
import com.aquames.module.production.dto.ReportQueryDTO;
import com.aquames.module.production.dto.ReportSaveDTO;
import com.aquames.module.production.vo.ReportVO;

/**
 * 生产报工服务。
 */
public interface ReportService {

    PageResult<ReportVO> page(ReportQueryDTO query);

    ReportVO getById(Long reportId);

    /** 新增报工：校验工单/工序/员工/工位，累计工序报工并同步工单完工与合格数量 */
    void reportWork(ReportSaveDTO dto);

    /** 删除报工：仅生产中/已发布工单可删，重算工序与工单汇总 */
    void delete(Long reportId);
}
