package com.aquames.module.base.service;

import com.aquames.common.PageResult;
import com.aquames.module.base.dto.MaterialQueryDTO;
import com.aquames.module.base.dto.MaterialSaveDTO;
import com.aquames.module.base.entity.BasMaterial;

import java.util.List;

/**
 * 物料产品服务。
 */
public interface MaterialService {

    PageResult<BasMaterial> page(MaterialQueryDTO query);

    BasMaterial getById(Long materialId);

    List<BasMaterial> options(Integer materialType, Integer status);

    void add(MaterialSaveDTO dto);

    void update(MaterialSaveDTO dto);

    void delete(Long materialId);
}