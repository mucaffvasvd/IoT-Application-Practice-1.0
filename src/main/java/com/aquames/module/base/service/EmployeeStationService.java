package com.aquames.module.base.service;

import com.aquames.common.PageResult;
import com.aquames.module.base.dto.EmployeeStationQueryDTO;
import com.aquames.module.base.dto.EmployeeStationSaveDTO;
import com.aquames.module.base.vo.EmployeeStationVO;

/**
 * 员工工位绑定服务。
 */
public interface EmployeeStationService {

    PageResult<EmployeeStationVO> page(EmployeeStationQueryDTO query);

    void add(EmployeeStationSaveDTO dto);

    void changePrimary(EmployeeStationSaveDTO dto);

    void delete(Long empId, Long stationId);
}