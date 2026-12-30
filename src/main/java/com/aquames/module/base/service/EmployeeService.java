package com.aquames.module.base.service;

import com.aquames.common.PageResult;
import com.aquames.module.base.dto.EmployeeQueryDTO;
import com.aquames.module.base.dto.EmployeeSaveDTO;
import com.aquames.module.base.entity.BasEmployee;
import com.aquames.module.base.vo.EmployeeVO;

import java.util.List;

/**
 * 员工档案服务。
 */
public interface EmployeeService {

    PageResult<EmployeeVO> page(EmployeeQueryDTO query);

    EmployeeVO getById(Long empId);

    List<BasEmployee> options();

    void add(EmployeeSaveDTO dto);

    void update(EmployeeSaveDTO dto);

    void delete(Long empId);
}