package com.aquames.module.process.service;

import com.aquames.common.PageResult;
import com.aquames.module.process.dto.RouteProcessQueryDTO;
import com.aquames.module.process.dto.RouteProcessSaveDTO;
import com.aquames.module.process.dto.RouteQueryDTO;
import com.aquames.module.process.dto.RouteSaveDTO;
import com.aquames.module.process.vo.RouteProcessVO;
import com.aquames.module.process.vo.RouteVO;

import java.util.List;

/**
 * 工艺管理服务二：工艺路线与路线工序配置。
 */
public interface RouteService {

    PageResult<RouteVO> page(RouteQueryDTO query);

    List<RouteVO> options(Integer status);

    RouteVO getById(Long routeId);

    void add(RouteSaveDTO dto);

    void update(RouteSaveDTO dto);

    void delete(Long routeId);

    void changeStatus(Long routeId, Integer status);

    PageResult<RouteProcessVO> pageProcess(RouteProcessQueryDTO query);

    void addProcess(RouteProcessSaveDTO dto);

    void updateProcess(RouteProcessSaveDTO dto);

    void deleteProcess(Long rpId);
}