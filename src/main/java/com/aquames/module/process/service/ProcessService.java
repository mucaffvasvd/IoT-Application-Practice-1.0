package com.aquames.module.process.service;

import com.aquames.common.PageResult;
import com.aquames.module.process.dto.ProcessQueryDTO;
import com.aquames.module.process.dto.ProcessSaveDTO;
import com.aquames.module.process.dto.ProcessStationQueryDTO;
import com.aquames.module.process.dto.ProcessStationSaveDTO;
import com.aquames.module.process.entity.PrcProcess;
import com.aquames.module.process.vo.ProcessStationVO;

import java.util.List;

/**
 * 工艺管理服务一：工序字典与工序工站配置。
 */
public interface ProcessService {

    PageResult<PrcProcess> page(ProcessQueryDTO query);

    List<PrcProcess> options(Integer status);

    PrcProcess getById(Long processId);

    void add(ProcessSaveDTO dto);

    void update(ProcessSaveDTO dto);

    void delete(Long processId);

    PageResult<ProcessStationVO> pageStation(ProcessStationQueryDTO query);

    void addStation(ProcessStationSaveDTO dto);

    void updateStation(ProcessStationSaveDTO dto);

    void deleteStation(Long processId, Long stationId);
}