package com.aquames.module.base.service;

import com.aquames.common.PageResult;
import com.aquames.module.base.dto.BomQueryDTO;
import com.aquames.module.base.dto.BomSaveDTO;
import com.aquames.module.base.vo.BomVO;

import java.util.List;

/**
 * BOM 管理服务。
 */
public interface BomService {

    PageResult<BomVO> page(BomQueryDTO query);

    BomVO detail(Long bomId);

    List<BomVO> options(Long productId, Integer status);

    void add(BomSaveDTO dto);

    void update(BomSaveDTO dto);

    void delete(Long bomId);

    /** 状态切换：status=1 启用（同产品其他启用 BOM 自动停用），status=2 停用 */
    void changeStatus(Long bomId, Integer status);
}