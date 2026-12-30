package com.aquames.module.base.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.framework.security.SecurityUtils;
import com.aquames.module.base.dto.MaterialQueryDTO;
import com.aquames.module.base.dto.MaterialSaveDTO;
import com.aquames.module.base.entity.BasMaterial;
import com.aquames.module.base.mapper.MaterialMapper;
import com.aquames.module.base.service.MaterialService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 物料产品服务实现。
 */
@Service
public class MaterialServiceImpl implements MaterialService {

    private final MaterialMapper materialMapper;

    public MaterialServiceImpl(MaterialMapper materialMapper) {
        this.materialMapper = materialMapper;
    }

    @Override
    public PageResult<BasMaterial> page(MaterialQueryDTO query) {
        query.setMaterialCode(trimToNull(query.getMaterialCode()));
        query.setMaterialName(trimToNull(query.getMaterialName()));
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<BasMaterial> list = materialMapper.selectMaterialList(query);
        PageInfo<BasMaterial> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    public BasMaterial getById(Long materialId) {
        BasMaterial material = materialMapper.selectById(materialId);
        if (material == null) {
            throw new BusinessException("物料不存在");
        }
        return material;
    }

    @Override
    public List<BasMaterial> options(Integer materialType, Integer status) {
        return materialMapper.selectOptions(materialType, status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(MaterialSaveDTO dto) {
        String code = dto.getMaterialCode().trim();
        if (materialMapper.countByCode(code, null) > 0) {
            throw new BusinessException("物料编码已存在");
        }
        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        BasMaterial material = new BasMaterial();
        material.setMaterialCode(code);
        material.setMaterialName(dto.getMaterialName().trim());
        material.setMaterialType(dto.getMaterialType());
        material.setSpec(trimToNull(dto.getSpec()));
        material.setUnit(dto.getUnit().trim());
        material.setShelfLifeDays(dto.getShelfLifeDays());
        material.setSafetyStock(dto.getSafetyStock() == null ? BigDecimal.ZERO : dto.getSafetyStock());
        material.setStatus(dto.getStatus() == null ? Constants.MATERIAL_ENABLED : dto.getStatus());
        material.setRemark(trimToNull(dto.getRemark()));
        material.setCreateBy(operator);
        material.setCreateTime(now);
        material.setUpdateBy(operator);
        material.setUpdateTime(now);
        materialMapper.insert(material);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(MaterialSaveDTO dto) {
        if (dto.getMaterialId() == null) {
            throw new BusinessException("物料ID不能为空");
        }
        BasMaterial existing = materialMapper.selectById(dto.getMaterialId());
        if (existing == null) {
            throw new BusinessException("物料不存在");
        }
        String code = dto.getMaterialCode().trim();
        if (materialMapper.countByCode(code, existing.getMaterialId()) > 0) {
            throw new BusinessException("物料编码已存在");
        }
        if (!dto.getMaterialType().equals(existing.getMaterialType())
                && materialMapper.countBomProductRef(existing.getMaterialId()) > 0) {
            throw new BusinessException("该物料已被 BOM 作为产品引用，不能修改物料类型");
        }
        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        BasMaterial material = new BasMaterial();
        material.setMaterialId(existing.getMaterialId());
        material.setMaterialCode(code);
        material.setMaterialName(dto.getMaterialName().trim());
        material.setMaterialType(dto.getMaterialType());
        material.setSpec(trimToNull(dto.getSpec()));
        material.setUnit(dto.getUnit().trim());
        material.setShelfLifeDays(dto.getShelfLifeDays());
        material.setSafetyStock(dto.getSafetyStock() == null ? BigDecimal.ZERO : dto.getSafetyStock());
        material.setStatus(dto.getStatus() == null ? existing.getStatus() : dto.getStatus());
        material.setRemark(trimToNull(dto.getRemark()));
        material.setUpdateBy(operator);
        material.setUpdateTime(now);
        materialMapper.update(material);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long materialId) {
        BasMaterial existing = materialMapper.selectById(materialId);
        if (existing == null) {
            throw new BusinessException("物料不存在");
        }
        if (materialMapper.countBomProductRef(materialId) > 0) {
            throw new BusinessException("该物料已被 BOM 作为产品引用，不能删除");
        }
        if (materialMapper.countBomItemRef(materialId) > 0) {
            throw new BusinessException("该物料已被 BOM 明细引用，不能删除");
        }
        if (materialMapper.countBatchRef(materialId) > 0) {
            throw new BusinessException("该物料存在库存批次，不能删除");
        }
        if (materialMapper.countTransactionRef(materialId) > 0) {
            throw new BusinessException("该物料存在库存流水，不能删除");
        }
        if (materialMapper.countOtherRef(materialId) > 0) {
            throw new BusinessException("该物料已被生产订单/工单/工艺路线引用，不能删除");
        }
        materialMapper.deleteById(materialId);
    }

    private static String trimToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }
}