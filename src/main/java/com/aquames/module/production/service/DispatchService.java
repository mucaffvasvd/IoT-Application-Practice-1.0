package com.aquames.module.production.service;

import com.aquames.common.PageResult;
import com.aquames.module.production.dto.DispatchQueryDTO;
import com.aquames.module.production.dto.DispatchSaveDTO;
import com.aquames.module.production.vo.DispatchVO;

/**
 * 派工任务服务。
 */
public interface DispatchService {

    PageResult<DispatchVO> page(DispatchQueryDTO query);

    DispatchVO getById(Long dispatchId);

    void add(DispatchSaveDTO dto);

    void update(DispatchSaveDTO dto);
}
